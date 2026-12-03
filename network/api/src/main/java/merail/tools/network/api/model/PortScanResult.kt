package merail.tools.network.api.model

data class PortScanResult(
    val port: Int,
    val open: Boolean,
)
