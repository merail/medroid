package merail.tools.network.api.model

data class PingResult(
    val attempt: Int,
    val success: Boolean,
    val timeMs: Long,
    val address: String,
    val error: String?,
)
