package merail.tools.widget

import android.content.Context
import dagger.hilt.android.EntryPointAccessors
import merail.tools.network.api.model.CurrentNetworkInfo

internal data class DeviceSummary(
    val androidLabel: String,
    val model: String,
    val manufacturer: String,
    val ramAvailableGb: Float,
    val ramTotalGb: Float,
    val storageAvailableGb: Float,
    val storageTotalGb: Float,
)

internal fun widgetEntryPoint(context: Context): WidgetEntryPoint =
    EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)

internal fun loadDeviceSummary(context: Context): DeviceSummary {
    val entry = widgetEntryPoint(context)
    val os = entry.osDataInformer.getAndroidVersion()
    val device = entry.deviceDataInformer
    return DeviceSummary(
        androidLabel = "${os.releaseValue} (API ${os.sdkValue})",
        model = device.getModel(),
        manufacturer = device.getManufacturer(),
        ramAvailableGb = device.getAvailableRam(),
        ramTotalGb = device.getTotalRam(),
        storageAvailableGb = device.getAvailableStorage(),
        storageTotalGb = device.getTotalStorage(),
    )
}

internal suspend fun loadCurrentNetwork(context: Context): CurrentNetworkInfo =
    widgetEntryPoint(context).networkDiagnostics.getCurrentNetwork()
