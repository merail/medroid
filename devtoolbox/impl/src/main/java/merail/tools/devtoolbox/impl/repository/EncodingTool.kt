package merail.tools.devtoolbox.impl.repository

import android.util.Base64
import merail.tools.core.MD5
import merail.tools.core.SHA_1
import merail.tools.core.SHA_256
import merail.tools.devtoolbox.api.IEncodingTool
import java.security.MessageDigest
import javax.inject.Inject

internal class EncodingTool @Inject constructor() : IEncodingTool {

    override fun encodeBase64(text: String): String =
        Base64.encodeToString(text.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

    override fun decodeBase64(text: String): String =
        Base64.decode(text, Base64.DEFAULT).toString(Charsets.UTF_8)

    override fun md5(text: String): String = digest(MD5, text)

    override fun sha1(text: String): String = digest(SHA_1, text)

    override fun sha256(text: String): String = digest(SHA_256, text)

    private fun digest(algorithm: String, text: String): String =
        MessageDigest.getInstance(algorithm)
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { BYTE_HEX_FORMAT.format(it.toInt() and 0xFF) }

    private companion object {
        const val BYTE_HEX_FORMAT = "%02x"
    }
}
