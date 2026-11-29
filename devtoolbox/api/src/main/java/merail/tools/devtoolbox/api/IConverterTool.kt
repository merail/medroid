package merail.tools.devtoolbox.api

interface IConverterTool {
    fun pxToDp(px: Int, density: Float): Float
    fun dpToPx(dp: Float, density: Float): Int
    fun epochToIso(epochSeconds: Long): String
    fun isoToEpoch(iso: String): Long
}
