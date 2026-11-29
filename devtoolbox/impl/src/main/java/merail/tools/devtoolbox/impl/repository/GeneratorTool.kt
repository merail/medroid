package merail.tools.devtoolbox.impl.repository

import merail.tools.devtoolbox.api.IGeneratorTool
import java.security.SecureRandom
import java.util.UUID
import javax.inject.Inject

internal class GeneratorTool @Inject constructor() : IGeneratorTool {

    override fun uuid(): String = UUID.randomUUID().toString()

    override fun randomString(length: Int): String {
        val safeLength = length.coerceIn(1, MAX_LENGTH)
        val random = SecureRandom()
        return buildString {
            repeat(safeLength) {
                append(ALPHABET[random.nextInt(ALPHABET.length)])
            }
        }
    }

    private companion object {
        const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        const val MAX_LENGTH = 1024
    }
}
