package com.zenyx.launcher

object VersionProfileRules {
    private val versionPattern = Regex("^(\\d+\\.\\d+(\\.\\d+)?|\\d{2}w\\d{2}[a-z])$")
    private val namePattern = Regex("^[A-Za-z0-9 _-]{3,24}$")
    private val loaderPattern = Regex("^[A-Za-z][A-Za-z0-9 _-]{1,19}$")

    fun isValidName(value: String): Boolean = namePattern.matches(value.trim())
    fun isValidVersion(value: String): Boolean = versionPattern.matches(value.trim())
    fun isValidLoader(value: String): Boolean = loaderPattern.matches(value.trim())
}
