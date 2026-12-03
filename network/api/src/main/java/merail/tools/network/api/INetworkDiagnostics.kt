package merail.tools.network.api

import merail.tools.network.api.model.CurrentNetworkInfo
import merail.tools.network.api.model.DnsRecord
import merail.tools.network.api.model.PingResult
import merail.tools.network.api.model.PortScanResult

interface INetworkDiagnostics {

    suspend fun getCurrentNetwork(): CurrentNetworkInfo

    suspend fun tcpPing(
        host: String,
        port: Int,
        attempts: Int,
        timeoutMs: Int,
    ): List<PingResult>

    suspend fun dnsLookup(host: String): List<DnsRecord>

    suspend fun portScan(
        host: String,
        startPort: Int,
        endPort: Int,
        timeoutMs: Int,
    ): List<PortScanResult>

    suspend fun whois(domain: String): String
}
