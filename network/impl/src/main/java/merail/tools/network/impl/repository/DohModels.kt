package merail.tools.network.impl.repository

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DohResponse(
    @SerialName("Status") val status: Int = -1,
    @SerialName("Answer") val answer: List<DohAnswer> = emptyList(),
)

@Serializable
internal data class DohAnswer(
    @SerialName("name") val name: String = "",
    @SerialName("type") val type: Int = 0,
    @SerialName("TTL") val ttl: Long = 0,
    @SerialName("data") val data: String = "",
)
