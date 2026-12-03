package merail.tools.info.api

interface ISystemServicesInformer {
    fun getWebViewVersion(): String

    fun getGooglePlayServicesVersion(): String
}
