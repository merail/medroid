package merail.tools.devtoolbox.impl.repository

import merail.tools.devtoolbox.api.IConverterTool
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

internal class ConverterTool @Inject constructor() : IConverterTool {

    override fun pxToDp(px: Int, density: Float): Float = px / density

    override fun dpToPx(dp: Float, density: Float): Int = (dp * density).toInt()

    override fun epochToIso(epochSeconds: Long): String =
        Instant.ofEpochSecond(epochSeconds)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

    override fun isoToEpoch(iso: String): Long =
        LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .epochSecond
}
