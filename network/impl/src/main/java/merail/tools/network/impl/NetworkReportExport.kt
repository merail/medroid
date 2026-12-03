package merail.tools.network.impl

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import merail.tools.core.orDash
import merail.tools.network.api.model.CurrentNetworkInfo
import merail.tools.network.api.model.DnsRecord
import merail.tools.network.api.model.PingResult
import merail.tools.network.api.model.PortScanResult

private val jsonEncoder = Json { prettyPrint = true }

/**
 * Stable, machine-readable export of the network diagnostics results for LLMs and scripts.
 *
 * Keys are English and independent of UI labels. Bump [NETWORK_SCHEMA_VERSION] on any
 * breaking change so prompts and scripts can detect the shape they are reading.
 */
internal fun buildNetworkReportJson(viewModel: NetworkViewModel): String =
    jsonEncoder.encodeToString(viewModel.toReport())

/** Human-readable Markdown export; mirrors the JSON keys so both formats stay in sync. */
internal fun buildNetworkReportMarkdown(viewModel: NetworkViewModel): String =
    viewModel.toReport().toMarkdown()

private fun NetworkViewModel.toReport() = NetworkReportJson(
    schemaVersion = NETWORK_SCHEMA_VERSION,
    currentNetwork = currentNetwork.value?.toJson(),
    currentNetworkError = currentNetworkError.value,
    ping = PingJson(
        host = lastPingHost,
        port = lastPingPort,
        results = pingResults.value.map { it.toJson() },
        error = pingError.value,
    ),
    dns = DnsJson(
        host = lastDnsHost,
        records = dnsRecords.value.map { it.toJson() },
        error = dnsError.value,
    ),
    portScan = PortScanJson(
        host = lastPortScanHost,
        startPort = lastPortScanStartPort,
        endPort = lastPortScanEndPort,
        openPorts = portScanResults.value.filter { it.open }.map { it.port },
        error = portScanError.value,
    ),
    whois = WhoisJson(
        domain = lastWhoisDomain,
        text = whoisText.value,
        error = whoisError.value,
    ),
)

private fun CurrentNetworkInfo.toJson() = CurrentNetworkJson(
    ipAddress = ipAddress,
    gateway = gateway,
    dnsServers = dnsServers,
    linkSpeedMbps = linkSpeedMbps,
    wifiBand = wifiBand,
    wifiChannel = wifiChannel,
    wifiSignalDbm = wifiSignalDbm,
    wifiSignalPercent = wifiSignalPercent,
)

private fun PingResult.toJson() = PingResultJson(
    attempt = attempt,
    success = success,
    timeMs = timeMs,
    address = address,
    error = error,
)

private fun DnsRecord.toJson() = DnsRecordJson(
    type = type,
    value = value,
    ttl = ttl,
)

@Serializable
private data class NetworkReportJson(
    val schemaVersion: Int,
    val currentNetwork: CurrentNetworkJson?,
    val currentNetworkError: String?,
    val ping: PingJson,
    val dns: DnsJson,
    val portScan: PortScanJson,
    val whois: WhoisJson,
)

@Serializable
private data class CurrentNetworkJson(
    val ipAddress: String,
    val gateway: String,
    val dnsServers: List<String>,
    val linkSpeedMbps: Int,
    val wifiBand: String?,
    val wifiChannel: Int?,
    val wifiSignalDbm: Int?,
    val wifiSignalPercent: Int?,
)

@Serializable
private data class PingJson(
    val host: String,
    val port: Int,
    val results: List<PingResultJson>,
    val error: String?,
)

@Serializable
private data class PingResultJson(
    val attempt: Int,
    val success: Boolean,
    val timeMs: Long,
    val address: String,
    val error: String?,
)

@Serializable
private data class DnsJson(
    val host: String,
    val records: List<DnsRecordJson>,
    val error: String?,
)

@Serializable
private data class DnsRecordJson(
    val type: String,
    val value: String,
    val ttl: Long?,
)

@Serializable
private data class PortScanJson(
    val host: String,
    val startPort: Int,
    val endPort: Int,
    val openPorts: List<Int>,
    val error: String?,
)

@Serializable
private data class WhoisJson(
    val domain: String,
    val text: String,
    val error: String?,
)

private fun NetworkReportJson.toMarkdown(): String = buildString {
    appendLine("# Network diagnostics")
    appendLine()
    appendLine("**schemaVersion:** $schemaVersion")
    appendLine()

    appendLine("## Current network")
    appendLine()
    val network = currentNetwork
    if (network == null) {
        appendLine("- **status:** ${currentNetworkError ?: "not available"}")
    } else {
        network.toEntries().forEach { (key, value) ->
            appendLine("- **$key:** ${value.orDash()}")
        }
        currentNetworkError?.let { appendLine("- **error:** $it") }
    }
    appendLine()

    appendLine("## Ping")
    appendLine()
    appendLine("- **host:** ${ping.host.orDash()}")
    appendLine("- **port:** ${ping.port.takeIf { it > 0 }?.toString().orEmpty().orDash()}")
    ping.error?.let { appendLine("- **error:** $it") }
    if (ping.results.isEmpty()) {
        appendLine("- _no results_")
    } else {
        ping.results.forEach { result ->
            appendLine(
                if (result.success) {
                    "- #${result.attempt}: ${result.timeMs} ms"
                } else {
                    "- #${result.attempt}: no response${result.error?.let { " ($it)" }.orEmpty()}"
                }
            )
        }
    }
    appendLine()

    appendLine("## DNS")
    appendLine()
    appendLine("- **host:** ${dns.host.orDash()}")
    dns.error?.let { appendLine("- **error:** $it") }
    if (dns.records.isEmpty()) {
        appendLine("- _no records_")
    } else {
        dns.records.forEach { record ->
            appendLine("- **${record.type}:** ${record.value}${record.ttl?.let { " (TTL ${it}s)" }.orEmpty()}")
        }
    }
    appendLine()

    appendLine("## Port scan")
    appendLine()
    appendLine("- **host:** ${portScan.host.orDash()}")
    appendLine("- **range:** ${portScan.startPort.takeIf { it > 0 }?.toString().orEmpty().orDash()}-${portScan.endPort.takeIf { it > 0 }?.toString().orEmpty().orDash()}")
    portScan.error?.let { appendLine("- **error:** $it") }
    appendLine("- **open ports:** ${portScan.openPorts.joinToString(", ").orDash()}")
    appendLine()

    appendLine("## Whois")
    appendLine()
    appendLine("- **domain:** ${whois.domain.orDash()}")
    whois.error?.let { appendLine("- **error:** $it") }
    if (whois.text.isBlank()) {
        appendLine("- _no result_")
    } else {
        appendLine()
        appendLine("```")
        appendLine(whois.text.trim())
        appendLine("```")
    }
    appendLine()
}

private fun CurrentNetworkJson.toEntries(): List<Pair<String, String>> = listOf(
    "ipAddress" to ipAddress,
    "gateway" to gateway,
    "dnsServers" to dnsServers.joinToString(", "),
    "linkSpeedMbps" to linkSpeedMbps.takeIf { it > 0 }?.toString().orEmpty(),
    "wifiBand" to wifiBand.orEmpty(),
    "wifiChannel" to wifiChannel?.toString().orEmpty(),
    "wifiSignalDbm" to wifiSignalDbm?.toString().orEmpty(),
    "wifiSignalPercent" to wifiSignalPercent?.toString().orEmpty(),
)

private const val NETWORK_SCHEMA_VERSION = 1
