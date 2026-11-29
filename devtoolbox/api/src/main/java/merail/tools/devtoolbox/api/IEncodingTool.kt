package merail.tools.devtoolbox.api

interface IEncodingTool {
    fun encodeBase64(text: String): String
    fun decodeBase64(text: String): String
    fun md5(text: String): String
    fun sha1(text: String): String
    fun sha256(text: String): String
}
