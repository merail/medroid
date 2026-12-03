package merail.tools.info.impl.repository

import android.content.Context
import android.content.pm.FeatureInfo
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.media.MediaCodecList
import android.opengl.GLES20
import dagger.hilt.android.qualifiers.ApplicationContext
import merail.tools.core.ILogger
import merail.tools.info.api.IHardwareDataInformer
import javax.inject.Inject

internal class HardwareDataInformer @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val logger: ILogger,
) : IHardwareDataInformer {

    private val packageManager = context.packageManager

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    override fun getHardwareFeatures(): String =
        packageManager.systemAvailableFeatures
            .mapNotNull { it.name }
            .sorted()
            .joinToString(LIST_SEPARATOR)

    override fun getSensors(): String =
        sensorManager.getSensorList(Sensor.TYPE_ALL)
            .map { it.name }
            .sorted()
            .joinToString(LIST_SEPARATOR)

    override fun getMediaCodecs(): String =
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
            .map { it.name }
            .sorted()
            .joinToString(LIST_SEPARATOR)

    override fun getOpenglEsVersion(): String = readGlString(GLES20.GL_VERSION)

    override fun getOpenglEsVendor(): String = readGlString(GLES20.GL_VENDOR)

    override fun getOpenglEsRenderer(): String = readGlString(GLES20.GL_RENDERER)

    override fun getVulkanVersion(): String =
        readVulkanFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION)
            ?.version
            ?.let(::decodeVulkanVersion)
            .orEmpty()

    override fun getVulkanLevel(): String =
        readVulkanFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
            ?.version
            ?.toString()
            .orEmpty()

    private fun readGlString(name: Int): String =
        try {
            GLES20.glGetString(name).orEmpty()
        } catch (e: Exception) {
            logger.warn(TAG, "OpenGL ES string is unavailable without a GL context", e)
            ""
        }

    private fun readVulkanFeature(name: String): FeatureInfo? =
        packageManager.systemAvailableFeatures
            .firstOrNull { it.name == name }

    private fun decodeVulkanVersion(version: Int): String {
        val major = version shr VULKAN_MAJOR_SHIFT
        val minor = (version shr VULKAN_MINOR_SHIFT) and VULKAN_MINOR_MASK
        val patch = version and VULKAN_PATCH_MASK
        return VULKAN_VERSION_FORMAT.format(major, minor, patch)
    }

    private companion object {
        const val TAG = "HardwareDataInformer"
        const val LIST_SEPARATOR = ", "
        const val VULKAN_MAJOR_SHIFT = 22
        const val VULKAN_MINOR_SHIFT = 12
        const val VULKAN_MINOR_MASK = 0x3FF
        const val VULKAN_PATCH_MASK = 0xFFF
        const val VULKAN_VERSION_FORMAT = "%d.%d.%d"
    }
}
