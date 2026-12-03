package merail.tools.network.api.model

data class DnsRecord(
    val type: String,
    val value: String,
    val ttl: Long?,
)
