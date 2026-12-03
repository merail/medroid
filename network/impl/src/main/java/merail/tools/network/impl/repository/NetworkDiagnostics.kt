package merail.tools.network.impl.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.SystemClock
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import merail.tools.core.ILogger
import merail.tools.core.orZero
import merail.tools.network.api.INetworkDiagnostics
import merail.tools.network.api.model.CurrentNetworkInfo
import merail.tools.network.api.model.DnsRecord
import merail.tools.network.api.model.PingResult
import merail.tools.network.api.model.PortScanResult
import merail.tools.network.impl.R
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject

internal class NetworkDiagnostics @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val logger: ILogger,
) : INetworkDiagnostics {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getCurrentNetwork(): CurrentNetworkInfo = withContext(Dispatchers.IO) {
        val linkProperties = connectivityManager.getLinkProperties(connectivityManager.activeNetwork)
        val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)

        val ipAddress = linkProperties?.linkAddresses
            ?.firstOrNull { it.address is Inet4Address }
            ?.address?.hostAddress.orEmpty()

        val gateway = linkProperties?.routes
            ?.firstOrNull { it.isDefaultRoute }
            ?.gateway?.hostAddress.orEmpty()

        val dnsServers = linkProperties?.dnsServers
            ?.mapNotNull { it.hostAddress }
            .orEmpty()

        val wifiInfo = readWifiInfo(capabilities)
        val linkSpeedMbps = wifiInfo?.linkSpeed
            ?.takeIf { it > 0 }
            ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                capabilities?.linkDownstreamBandwidthKbps?.div(1000).orZero()
            } else {
                0
            }

        val bandAndChannel = wifiInfo?.frequency?.takeIf { it > 0 }?.let(::wifiBandAndChannel)

        CurrentNetworkInfo(
            ipAddress = ipAddress,
            gateway = gateway,
            dnsServers = dnsServers,
            linkSpeedMbps = linkSpeedMbps,
            wifiBand = bandAndChannel?.first,
            wifiChannel = bandAndChannel?.second,
            wifiSignalDbm = wifiInfo?.rssi?.takeIf { it != INVALID_RSSI },
        )
    }

    override suspend fun tcpPing(
        host: String,
        port: Int,
        attempts: Int,
        timeoutMs: Int,
    ): List<PingResult> = withContext(Dispatchers.IO) {
        val address = InetAddress.getByName(host)
        (1..attempts).map { attempt ->
            val startedAt = SystemClock.elapsedRealtime()
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(address, port), timeoutMs)
                }
                PingResult(
                    attempt = attempt,
                    success = true,
                    timeMs = SystemClock.elapsedRealtime() - startedAt,
                    address = address.hostAddress.orEmpty(),
                    error = null,
                )
            } catch (e: Exception) {
                logger.warn(TAG, "TCP ping failed for $host:$port (attempt $attempt)", e)
                PingResult(
                    attempt = attempt,
                    success = false,
                    timeMs = -1,
                    address = address.hostAddress.orEmpty(),
                    error = e.message,
                )
            }
        }
    }

    override suspend fun dnsLookup(host: String): List<DnsRecord> = withContext(Dispatchers.IO) {
        val records = mutableListOf<DnsRecord>()

        InetAddress.getAllByName(host).forEach { address ->
            val type = when (address) {
                is Inet4Address -> TYPE_A
                is Inet6Address -> TYPE_AAAA
                else -> return@forEach
            }
            records += DnsRecord(
                type = type,
                value = address.hostAddress ?: return@forEach,
                ttl = null,
            )
        }

        records += dohLookup(host, DOH_TYPE_MX)
        records += dohLookup(host, DOH_TYPE_TXT)

        records
    }

    override suspend fun portScan(
        host: String,
        startPort: Int,
        endPort: Int,
        timeoutMs: Int,
    ): List<PortScanResult> = withContext(Dispatchers.IO) {
        val address = InetAddress.getByName(host)
        val semaphore = Semaphore(MAX_CONCURRENT_SCANS)
        coroutineScope {
            (startPort..endPort).map { port ->
                async {
                    val open = semaphore.withPermit {
                        isPortOpen(address, port, timeoutMs)
                    }
                    PortScanResult(port = port, open = open)
                }
            }.awaitAll()
        }
    }

    override suspend fun whois(domain: String): String = withContext(Dispatchers.IO) {
        val tld = domain.substringAfterLast('.', domain)
        val ianaResponse = queryWhois(WHOIS_IANA_SERVER, tld)
        val referralServer = parseReferralServer(ianaResponse)
        referralServer?.let { queryWhois(it, domain) } ?: ianaResponse
    }

    private fun dohLookup(host: String, type: String): List<DnsRecord> {
        val url = "$DOH_ENDPOINT?name=${URLEncoder.encode(host, CHARSET_UTF_8)}&type=$type"
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = DOH_TIMEOUT_MS
            connection.readTimeout = DOH_TIMEOUT_MS
            connection.requestMethod = HTTP_METHOD_GET
            connection.setRequestProperty(HTTP_HEADER_ACCEPT, HTTP_ACCEPT_DNS_JSON)
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                logger.warn(TAG, "DoH returned HTTP ${connection.responseCode} for $type $host")
                return emptyList()
            }
            val body = connection.inputStream.bufferedReader().readText()
            val response = json.decodeFromString(DohResponse.serializer(), body)
            return response.answer.map { answer ->
                DnsRecord(
                    type = answer.type.toDnsType(),
                    value = answer.data,
                    ttl = answer.ttl,
                )
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun isPortOpen(address: InetAddress, port: Int, timeoutMs: Int): Boolean =
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(address, port), timeoutMs)
            }
            true
        } catch (e: Exception) {
            // A failed connect is the "port closed" result of the scan, not an error;
            // logging every closed port would flood logcat on a wide range.
            false
        }

    private fun queryWhois(server: String, query: String): String =
        Socket().use { socket ->
            socket.connect(InetSocketAddress(server, WHOIS_PORT), WHOIS_CONNECT_TIMEOUT_MS)
            socket.soTimeout = WHOIS_READ_TIMEOUT_MS
            // Flush without closing the writer: closing it would close the socket too.
            socket.getOutputStream().bufferedWriter().apply {
                write("$query\r\n")
                flush()
            }
            socket.getInputStream().bufferedReader().readText()
        }

    private fun parseReferralServer(response: String): String? =
        response.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.startsWith(WHOIS_REFERRAL_PREFIX, ignoreCase = true) }
            ?.substringAfter(':')
            ?.trim()

    private fun readWifiInfo(capabilities: NetworkCapabilities?): WifiInfo? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            capabilities?.transportInfo as? WifiInfo
        } else {
            readWifiInfoLegacy()
        }

    // API 26-28 have no NetworkCapabilities.getTransportInfo(), so the deprecated
    // WifiManager.connectionInfo is the only way to read the active Wi-Fi info there.
    @Suppress("DEPRECATION")
    private fun readWifiInfoLegacy(): WifiInfo? {
        val wifiManager = context.applicationContext
            .getSystemService(Context.WIFI_SERVICE) as WifiManager
        return wifiManager.connectionInfo.takeIf { it.networkId != -1 }
    }

    private fun wifiBandAndChannel(frequencyMhz: Int): Pair<String, Int>? = when (frequencyMhz) {
        CHANNEL_14_FREQUENCY_MHZ -> context.getString(R.string.network_band_2_4_ghz) to 14
        in 2412..2472 -> context.getString(R.string.network_band_2_4_ghz) to (frequencyMhz - 2412) / 5 + 1
        in 5035..5865 -> context.getString(R.string.network_band_5_ghz) to (frequencyMhz - 5000) / 5
        in 5955..7115 -> context.getString(R.string.network_band_6_ghz) to (frequencyMhz - 5950) / 5
        else -> null
    }

    private fun Int.toDnsType(): String = when (this) {
        1 -> TYPE_A
        15 -> TYPE_MX
        16 -> TYPE_TXT
        28 -> TYPE_AAAA
        else -> UNKNOWN_TYPE_PREFIX + this
    }

    private companion object {
        const val TAG = "NetworkDiagnostics"

        const val CHARSET_UTF_8 = "UTF-8"
        const val HTTP_METHOD_GET = "GET"
        const val HTTP_HEADER_ACCEPT = "Accept"
        const val HTTP_ACCEPT_DNS_JSON = "application/dns-json"
        const val WHOIS_REFERRAL_PREFIX = "refer:"
        const val UNKNOWN_TYPE_PREFIX = "TYPE_"

        const val WHOIS_PORT = 43
        const val WHOIS_IANA_SERVER = "whois.iana.org"
        const val WHOIS_CONNECT_TIMEOUT_MS = 10_000
        const val WHOIS_READ_TIMEOUT_MS = 15_000

        const val DOH_ENDPOINT = "https://dns.google/resolve"
        const val DOH_TIMEOUT_MS = 10_000
        const val DOH_TYPE_MX = "MX"
        const val DOH_TYPE_TXT = "TXT"

        const val MAX_CONCURRENT_SCANS = 64
        const val CHANNEL_14_FREQUENCY_MHZ = 2484
        const val INVALID_RSSI = -127

        const val TYPE_A = "A"
        const val TYPE_AAAA = "AAAA"
        const val TYPE_MX = "MX"
        const val TYPE_TXT = "TXT"
    }
}
