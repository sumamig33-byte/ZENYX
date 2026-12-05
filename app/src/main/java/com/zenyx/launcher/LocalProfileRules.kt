package com.zenyx.launcher

/**
 * Validation rules for device-local launcher profile names.
 *
 * Local profile names are identifiers inside ZENYX only; they do not authenticate
 * a Minecraft account or grant game ownership.
 */
object LocalProfileRules {
    private val validName = Regex("[A-Za-z0-9_]{3,16}")

    fun isValidName(value: String): Boolean = validName.matches(value)

    fun sanitizeInput(value: String): String =
        value.filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '_' }
            .take(16)
}
