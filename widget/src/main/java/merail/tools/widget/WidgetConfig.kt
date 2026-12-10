package merail.tools.widget

import android.content.Context

internal data class WidgetConfig(
    val showNetwork: Boolean = true,
    val showDevice: Boolean = true,
    val showGenerator: Boolean = true,
)

internal object WidgetPrefs {

    fun load(context: Context, appWidgetId: Int): WidgetConfig {
        val prefs = context.getSharedPreferences(PREFS_PREFIX + appWidgetId, Context.MODE_PRIVATE)
        return WidgetConfig(
            showNetwork = prefs.getBoolean(KEY_NETWORK, true),
            showDevice = prefs.getBoolean(KEY_DEVICE, true),
            showGenerator = prefs.getBoolean(KEY_GENERATOR, true),
        )
    }

    fun save(context: Context, appWidgetId: Int, config: WidgetConfig) {
        context.getSharedPreferences(PREFS_PREFIX + appWidgetId, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NETWORK, config.showNetwork)
            .putBoolean(KEY_DEVICE, config.showDevice)
            .putBoolean(KEY_GENERATOR, config.showGenerator)
            .apply()
    }

    fun remove(context: Context, appWidgetId: Int) {
        context.getSharedPreferences(PREFS_PREFIX + appWidgetId, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    private const val PREFS_PREFIX = "medroid_widget_"
    private const val KEY_NETWORK = "show_network"
    private const val KEY_DEVICE = "show_device"
    private const val KEY_GENERATOR = "show_generator"
}
