package merail.tools.devtoolbox.impl.repository

import merail.tools.devtoolbox.api.IColorTool
import merail.tools.devtoolbox.api.model.HslColor
import merail.tools.devtoolbox.api.model.RgbColor
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

internal class ColorTool @Inject constructor() : IColorTool {

    override fun hexToRgb(hex: String): RgbColor {
        val value = hex.trim().removePrefix(HEX_PREFIX)
        require(
            value.length == 6 &&
                value.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' },
        ) { "Invalid HEX color" }
        return RgbColor(
            red = value.substring(0, 2).toInt(16),
            green = value.substring(2, 4).toInt(16),
            blue = value.substring(4, 6).toInt(16),
        )
    }

    override fun rgbToHex(rgb: RgbColor): String =
        HEX_RGB_FORMAT.format(rgb.red, rgb.green, rgb.blue)

    override fun rgbToHsl(rgb: RgbColor): HslColor {
        val r = rgb.red / 255f
        val g = rgb.green / 255f
        val b = rgb.blue / 255f
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val lightness = (max + min) / 2f
        val delta = max - min

        if (delta == 0f) {
            return HslColor(hue = 0f, saturation = 0f, lightness = lightness)
        }

        val saturation = delta / (1f - abs(2f * lightness - 1f))
        val hue = when (max) {
            r -> 60f * (((g - b) / delta) % 6f)
            g -> 60f * ((b - r) / delta + 2f)
            else -> 60f * ((r - g) / delta + 4f)
        }

        return HslColor(
            hue = if (hue < 0f) hue + 360f else hue,
            saturation = saturation,
            lightness = lightness,
        )
    }

    override fun hslToRgb(hsl: HslColor): RgbColor {
        val hue = hsl.hue / 360f
        val saturation = hsl.saturation
        val lightness = hsl.lightness

        if (saturation == 0f) {
            val gray = (lightness * 255f).roundToInt()
            return RgbColor(red = gray, green = gray, blue = gray)
        }

        val q = if (lightness < 0.5f) lightness * (1f + saturation) else lightness + saturation - lightness * saturation
        val p = 2f * lightness - q

        return RgbColor(
            red = (hueToRgb(p, q, hue + 1f / 3f) * 255f).roundToInt(),
            green = (hueToRgb(p, q, hue) * 255f).roundToInt(),
            blue = (hueToRgb(p, q, hue - 1f / 3f) * 255f).roundToInt(),
        )
    }

    private fun hueToRgb(p: Float, q: Float, t: Float): Float {
        var value = t
        if (value < 0f) value += 1f
        if (value > 1f) value -= 1f
        return when {
            value < 1f / 6f -> p + (q - p) * 6f * value
            value < 1f / 2f -> q
            value < 2f / 3f -> p + (q - p) * (2f / 3f - value) * 6f
            else -> p
        }
    }

    private companion object {
        const val HEX_PREFIX = "#"
        const val HEX_RGB_FORMAT = "#%02X%02X%02X"
    }
}
