package merail.tools.devtoolbox.api

interface IGeneratorTool {
    fun uuid(): String
    fun randomString(length: Int): String
}
