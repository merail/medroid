package merail.tools.devtoolbox.api

import merail.tools.devtoolbox.api.model.HslColor
import merail.tools.devtoolbox.api.model.RgbColor

interface IColorTool {
    fun hexToRgb(hex: String): RgbColor
    fun rgbToHex(rgb: RgbColor): String
    fun rgbToHsl(rgb: RgbColor): HslColor
    fun hslToRgb(hsl: HslColor): RgbColor
}
