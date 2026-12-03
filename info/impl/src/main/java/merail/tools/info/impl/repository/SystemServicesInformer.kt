package merail.tools.info.impl.repository

import android.content.Context
import android.content.pm.PackageManager
import android.webkit.WebView
import dagger.hilt.android.qualifiers.ApplicationContext
import merail.tools.core.ILogger
import merail.tools.info.api.ISystemServicesInformer
import javax.inject.Inject

internal class SystemServicesInformer @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val logger: ILogger,
) : ISystemServicesInformer {

    override fun getWebViewVersion(): String {
        val packageInfo = try {
            WebView.getCurrentWebViewPackage()
        } catch (e: Exception) {
            logger.error(TAG, "Failed to read the WebView provider package", e)
            null
        }
        return packageInfo?.versionName.orEmpty()
    }

    override fun getGooglePlayServicesVersion(): String {
        val packageInfo = try {
            context.packageManager.getPackageInfo(GMS_PACKAGE, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            logger.info(TAG, "Google Play services is not installed")
            null
        } catch (e: Exception) {
            logger.error(TAG, "Failed to read the Google Play services package", e)
            null
        }
        return packageInfo?.versionName.orEmpty()
    }

    private companion object {
        const val TAG = "SystemServicesInformer"
        const val GMS_PACKAGE = "com.google.android.gms"
    }
}
