package merail.tools.core

const val EMPTY_PLACEHOLDER = "—"

fun String.orDash(): String = ifBlank { EMPTY_PLACEHOLDER }
