package merail.tools.info.impl

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import merail.tools.core.orDash
import merail.tools.info.api.model.NetworkConnectionType

private val jsonEncoder = Json { prettyPrint = true }

/**
 * Stable, machine-readable export of the device report for LLMs and scripts.
 *
 * Keys are English and independent of UI labels. Bump [JSON_SCHEMA_VERSION] on any
 * breaking change so prompts and scripts can detect the shape they are reading.
 */
internal fun buildDeviceReportJson(
    viewModel: InfoViewModel,
    isConnected: Boolean,
    networkConnection: NetworkConnectionType,
    ipAddress: String,
    windowInfo: WindowInfo,
): String = jsonEncoder.encodeToString(
    buildDeviceReport(viewModel, isConnected, networkConnection, ipAddress, windowInfo)
)

/** Human-readable Markdown export; mirrors the JSON keys so both formats stay in sync. */
internal fun buildDeviceReportMarkdown(
    viewModel: InfoViewModel,
    isConnected: Boolean,
    networkConnection: NetworkConnectionType,
    ipAddress: String,
    windowInfo: WindowInfo,
): String = buildDeviceReport(viewModel, isConnected, networkConnection, ipAddress, windowInfo).toMarkdown()

private fun buildDeviceReport(
    viewModel: InfoViewModel,
    isConnected: Boolean,
    networkConnection: NetworkConnectionType,
    ipAddress: String,
    windowInfo: WindowInfo,
) = DeviceReportJson(
    schemaVersion = JSON_SCHEMA_VERSION,
    display = DisplayJson(
        widthPx = viewModel.displayWidth,
        heightPx = viewModel.displayHeight,
        widthDp = viewModel.displayWidthDpi,
        heightDp = viewModel.displayHeightDpi,
        densityDpi = viewModel.displayDpi,
        densityQualifier = viewModel.displayDensityQualifier.name.lowercase(),
        refreshRateHz = viewModel.displayRefreshRate,
        windowSizeClass = windowInfo.sizeClass.name.lowercase(),
        windowWidthDp = windowInfo.widthDp,
        windowHeightDp = windowInfo.heightDp,
        statusBarHeightPx = windowInfo.statusBarPx,
        navigationBarHeightPx = windowInfo.navigationBarPx,
        cutout = CutoutJson(
            leftPx = windowInfo.cutoutLeftPx,
            topPx = windowInfo.cutoutTopPx,
            rightPx = windowInfo.cutoutRightPx,
            bottomPx = windowInfo.cutoutBottomPx,
        ),
    ),
    os = OsJson(
        release = viewModel.androidVersion.releaseValue,
        codename = viewModel.androidVersion.humanValue,
        sdk = viewModel.androidVersion.sdkValue,
        securityPatch = viewModel.patchLevel,
        buildId = viewModel.buildId,
    ),
    device = DeviceJson(
        manufacturer = viewModel.manufacturer,
        model = viewModel.model,
        brand = viewModel.brand,
        abi = viewModel.abis.toListValue(),
        cpuCores = viewModel.coresCount,
        ram = SizeJson(viewModel.availableRam, viewModel.totalRam),
        storage = SizeJson(viewModel.availableStorage, viewModel.totalStorage),
    ),
    network = NetworkJson(
        connected = isConnected,
        type = networkConnection.toJsonValue(),
        ipAddress = ipAddress,
    ),
    system = SystemJson(
        webViewVersion = viewModel.webViewVersion,
        googlePlayServicesVersion = viewModel.googlePlayServicesVersion,
    ),
    hardware = HardwareJson(
        features = viewModel.hardwareFeatures.toListValue(),
        sensors = viewModel.sensors.toListValue(),
        mediaCodecs = viewModel.mediaCodecs.toListValue(),
        opengl = OpenGlJson(
            version = viewModel.openglEsVersion,
            vendor = viewModel.openglEsVendor,
            renderer = viewModel.openglEsRenderer,
        ),
        vulkan = VulkanJson(
            version = viewModel.vulkanVersion,
            level = viewModel.vulkanLevel,
        ),
    ),
)

@Serializable
private data class DeviceReportJson(
    val schemaVersion: Int,
    val display: DisplayJson,
    val os: OsJson,
    val device: DeviceJson,
    val network: NetworkJson,
    val system: SystemJson,
    val hardware: HardwareJson,
)

@Serializable
private data class DisplayJson(
    val widthPx: Int,
    val heightPx: Int,
    val widthDp: Int,
    val heightDp: Int,
    val densityDpi: Int,
    val densityQualifier: String,
    val refreshRateHz: Int,
    val windowSizeClass: String,
    val windowWidthDp: Int,
    val windowHeightDp: Int,
    val statusBarHeightPx: Int,
    val navigationBarHeightPx: Int,
    val cutout: CutoutJson,
)

@Serializable
private data class CutoutJson(
    val leftPx: Int,
    val topPx: Int,
    val rightPx: Int,
    val bottomPx: Int,
)

@Serializable
private data class OsJson(
    val release: String,
    val codename: String,
    val sdk: Int,
    val securityPatch: String,
    val buildId: String,
)

@Serializable
private data class DeviceJson(
    val manufacturer: String,
    val model: String,
    val brand: String,
    val abi: List<String>,
    val cpuCores: Int,
    val ram: SizeJson,
    val storage: SizeJson,
)

@Serializable
private data class SizeJson(
    val availableGb: Float,
    val totalGb: Float,
)

@Serializable
private data class NetworkJson(
    val connected: Boolean,
    val type: String,
    val ipAddress: String,
)

@Serializable
private data class SystemJson(
    val webViewVersion: String,
    val googlePlayServicesVersion: String,
)

@Serializable
private data class HardwareJson(
    val features: List<String>,
    val sensors: List<String>,
    val mediaCodecs: List<String>,
    val opengl: OpenGlJson,
    val vulkan: VulkanJson,
)

@Serializable
private data class OpenGlJson(
    val version: String,
    val vendor: String,
    val renderer: String,
)

@Serializable
private data class VulkanJson(
    val version: String,
    val level: String,
)

private fun NetworkConnectionType.toJsonValue(): String = when (this) {
    NetworkConnectionType.MOBILE -> "mobile"
    NetworkConnectionType.WI_FI -> "wifi"
    NetworkConnectionType.OTHER -> "other"
    NetworkConnectionType.NONE -> "none"
}

private fun String.toListValue(): List<String> =
    if (isBlank()) emptyList() else split(',').map { it.trim() }.filter { it.isNotEmpty() }

private fun DeviceReportJson.toMarkdown(): String = buildString {
    appendLine("# Device report")
    appendLine()
    appendLine("**schemaVersion:** $schemaVersion")
    appendLine()
    appendSection("Display", display.toEntries())
    appendSection("OS", os.toEntries())
    appendSection("Device", device.toEntries())
    appendSection("Network", network.toEntries())
    appendSection("System", system.toEntries())
    appendSection("Hardware", hardware.toEntries())
}

private fun DisplayJson.toEntries(): List<Pair<String, String>> = listOf(
    "widthPx" to widthPx.toString(),
    "heightPx" to heightPx.toString(),
    "widthDp" to widthDp.toString(),
    "heightDp" to heightDp.toString(),
    "densityDpi" to densityDpi.toString(),
    "densityQualifier" to densityQualifier,
    "refreshRateHz" to refreshRateHz.toString(),
    "windowSizeClass" to windowSizeClass,
    "windowWidthDp" to windowWidthDp.toString(),
    "windowHeightDp" to windowHeightDp.toString(),
    "statusBarHeightPx" to statusBarHeightPx.toString(),
    "navigationBarHeightPx" to navigationBarHeightPx.toString(),
    "cutout.leftPx" to cutout.leftPx.toString(),
    "cutout.topPx" to cutout.topPx.toString(),
    "cutout.rightPx" to cutout.rightPx.toString(),
    "cutout.bottomPx" to cutout.bottomPx.toString(),
)

private fun OsJson.toEntries(): List<Pair<String, String>> = listOf(
    "release" to release,
    "codename" to codename,
    "sdk" to sdk.toString(),
    "securityPatch" to securityPatch,
    "buildId" to buildId,
)

private fun DeviceJson.toEntries(): List<Pair<String, String>> = listOf(
    "manufacturer" to manufacturer,
    "model" to model,
    "brand" to brand,
    "abi" to abi.joinToString(", "),
    "cpuCores" to cpuCores.toString(),
    "ram.availableGb" to ram.availableGb.toString(),
    "ram.totalGb" to ram.totalGb.toString(),
    "storage.availableGb" to storage.availableGb.toString(),
    "storage.totalGb" to storage.totalGb.toString(),
)

private fun NetworkJson.toEntries(): List<Pair<String, String>> = listOf(
    "connected" to connected.toString(),
    "type" to type,
    "ipAddress" to ipAddress,
)

private fun SystemJson.toEntries(): List<Pair<String, String>> = listOf(
    "webViewVersion" to webViewVersion,
    "googlePlayServicesVersion" to googlePlayServicesVersion,
)

private fun HardwareJson.toEntries(): List<Pair<String, String>> = listOf(
    "features" to features.joinToString(", "),
    "sensors" to sensors.joinToString(", "),
    "mediaCodecs" to mediaCodecs.joinToString(", "),
    "opengl.version" to opengl.version,
    "opengl.vendor" to opengl.vendor,
    "opengl.renderer" to opengl.renderer,
    "vulkan.version" to vulkan.version,
    "vulkan.level" to vulkan.level,
)

private fun StringBuilder.appendSection(title: String, entries: List<Pair<String, String>>) {
    appendLine("## $title")
    appendLine()
    entries.forEach { (key, value) ->
        appendLine("- **$key:** ${value.orDash()}")
    }
    appendLine()
}

private const val JSON_SCHEMA_VERSION = 1