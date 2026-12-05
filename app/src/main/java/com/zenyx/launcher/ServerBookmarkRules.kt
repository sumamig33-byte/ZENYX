package com.zenyx.launcher

object ServerBookmarkRules {
    fun isValidHost(value: String): Boolean {
        val host = value.trim()
        if (host.isEmpty() || host.length > 253 || host.any { it.isWhitespace() }) return false
        if (host.startsWith(".") || host.endsWith(".") || ".." in host) return false

        val labels = host.split(".")
        if (labels.all { label -> label.all(Char::isDigit) }) {
            if (labels.size != 4) return false
            return labels.all { label ->
                label.length in 1..3 && label.toIntOrNull()?.let { it in 0..255 } == true
            }
        }

        return labels.all { label ->
            label.isNotEmpty() &&
                label.length <= 63 &&
                label.first().isAsciiAlphaNumeric() &&
                label.last().isAsciiAlphaNumeric() &&
                label.all { it.isAsciiAlphaNumeric() || it == '-' }
        }
    }

    fun isValidPort(value: String): Boolean {
        val port = value.toIntOrNull() ?: return false
        return port in 1..65535
    }

    fun normalizedHost(value: String): String = value.trim().lowercase()

    private fun Char.isAsciiAlphaNumeric(): Boolean =
        this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
}
