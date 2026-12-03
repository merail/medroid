package merail.tools.packages.impl

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import merail.tools.core.orDash
import merail.tools.packages.api.model.AppDetails
import java.time.Instant

private val jsonEncoder = Json { prettyPrint = true }

/**
 * Stable, machine-readable export of a single app's details for LLMs and scripts.
 *
 * Keys are English and independent of UI labels. Bump [APP_DETAILS_SCHEMA_VERSION] on any
 * breaking change so prompts and scripts can detect the shape they are reading.
 */
internal fun buildAppDetailsJson(appDetails: AppDetails): String =
    jsonEncoder.encodeToString(appDetails.toJson())

/** Human-readable Markdown export; mirrors the JSON keys so both formats stay in sync. */
internal fun buildAppDetailsMarkdown(appDetails: AppDetails): String =
    appDetails.toJson().toMarkdown()

private fun AppDetails.toJson() = AppDetailsJson(
    schemaVersion = APP_DETAILS_SCHEMA_VERSION,
    appName = appName,
    packageName = packageName,
    apkPath = apkPath,
    launchActivity = launchActivity,
    versionName = versionName,
    versionCode = versionCode,
    minSdk = minSdk,
    targetSdk = targetSdk,
    debuggable = debuggable,
    isSystemApp = isSystemApp,
    installSource = installSource,
    firstInstallTime = firstInstallTime.toIsoInstant(),
    lastUpdateTime = lastUpdateTime.toIsoInstant(),
    sha1 = sha1,
    sha256 = sha256,
    permissions = permissions.map { permission ->
        PermissionJson(
            name = permission.name,
            granted = permission.granted,
        )
    },
)

@Serializable
private data class AppDetailsJson(
    val schemaVersion: Int,
    val appName: String,
    val packageName: String,
    val apkPath: String,
    val launchActivity: String?,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val debuggable: Boolean,
    val isSystemApp: Boolean,
    val installSource: String,
    val firstInstallTime: String?,
    val lastUpdateTime: String?,
    val sha1: String,
    val sha256: String,
    val permissions: List<PermissionJson>,
)

@Serializable
private data class PermissionJson(
    val name: String,
    val granted: Boolean?,
)

private fun AppDetailsJson.toMarkdown(): String = buildString {
    appendLine("# App details")
    appendLine()
    appendLine("**schemaVersion:** $schemaVersion")
    appendLine()
    appendSection(
        "App",
        listOf(
            "appName" to appName,
            "packageName" to packageName,
            "versionName" to versionName,
            "versionCode" to versionCode.toString(),
            "minSdk" to minSdk.toString(),
            "targetSdk" to targetSdk.toString(),
            "debuggable" to debuggable.toString(),
            "isSystemApp" to isSystemApp.toString(),
            "apkPath" to apkPath,
            "launchActivity" to launchActivity.orEmpty(),
        ),
    )
    appendSection(
        "Install",
        listOf(
            "installSource" to installSource,
            "firstInstallTime" to firstInstallTime.orEmpty(),
            "lastUpdateTime" to lastUpdateTime.orEmpty(),
        ),
    )
    appendSection(
        "Signatures",
        listOf(
            "sha1" to sha1,
            "sha256" to sha256,
        ),
    )
    appendLine("## Permissions")
    appendLine()
    if (permissions.isEmpty()) {
        appendLine("- _none_")
    } else {
        permissions.forEach { permission ->
            val status = when (permission.granted) {
                true -> "granted"
                false -> "denied"
                null -> "unknown"
            }
            appendLine("- **${permission.name}:** $status")
        }
    }
    appendLine()
}

private fun Long.toIsoInstant(): String? =
    if (this > 0) Instant.ofEpochMilli(this).toString() else null

private fun StringBuilder.appendSection(title: String, entries: List<Pair<String, String>>) {
    appendLine("## $title")
    appendLine()
    entries.forEach { (key, value) ->
        appendLine("- **$key:** ${value.orDash()}")
    }
    appendLine()
}

private const val APP_DETAILS_SCHEMA_VERSION = 1
