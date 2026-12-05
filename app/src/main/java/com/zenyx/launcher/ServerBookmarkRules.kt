package com.zenyx.launcher

object ServerBookmarkRules {
    fun isValidHost(value: String): Boolean {
        val host = value.trim()
        if (host.isEmpty() || host.length > 253 || host.any { it.isWhitespace() }) return false
        if (host.startsWith(".") || host.endsWith(".") || ".." in host) return false

        return host.split(".").all { label ->
            label.isNotEmpty() &&
                label.length <= 63 &&
                label.first().isLetterOrDigit() &&
                label.last().isLetterOrDigit() &&
                label.all { it.isLetterOrDigit() || it == '-' }
        }
    }

    fun isValidPort(value: String): Boolean {
        val port = value.toIntOrNull() ?: return false
        return port in 1..65535
    }

    fun normalizedHost(value: String): String = value.trim().lowercase()
}
