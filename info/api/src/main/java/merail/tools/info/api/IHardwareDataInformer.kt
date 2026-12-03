package merail.tools.info.api

interface IHardwareDataInformer {
    fun getHardwareFeatures(): String

    fun getSensors(): String

    fun getMediaCodecs(): String

    fun getOpenglEsVersion(): String

    fun getOpenglEsVendor(): String

    fun getOpenglEsRenderer(): String

    fun getVulkanVersion(): String

    fun getVulkanLevel(): String
}
