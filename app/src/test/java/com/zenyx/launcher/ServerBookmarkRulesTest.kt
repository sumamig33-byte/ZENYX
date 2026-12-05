package com.zenyx.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerBookmarkRulesTest {
    @Test
    fun acceptsDomainNamesAndIpv4Addresses() {
        assertTrue(ServerBookmarkRules.isValidHost("play.example.net"))
        assertTrue(ServerBookmarkRules.isValidHost("mc.example.org"))
        assertTrue(ServerBookmarkRules.isValidHost("192.168.1.20"))
        assertTrue(ServerBookmarkRules.isValidHost("localhost"))
    }

    @Test
    fun rejectsMalformedHosts() {
        listOf("", " ", ".example.net", "example.net.", "a..b", "-bad.example", "bad-.example", "bad host", "x".repeat(254))
            .forEach { assertFalse("Should reject: $it", ServerBookmarkRules.isValidHost(it)) }
    }

    @Test
    fun rejectsInvalidIpv4OctetsAndNonAsciiHostnames() {
        listOf("256.1.1.1", "192.168.1.999", "1.2.3", "1.2.3.4.5", "玩家.example")
            .forEach { assertFalse("Should reject: $it", ServerBookmarkRules.isValidHost(it)) }
    }

    @Test
    fun acceptsOnlyValidTcpPortNumbers() {
        assertTrue(ServerBookmarkRules.isValidPort("1"))
        assertTrue(ServerBookmarkRules.isValidPort("25565"))
        assertTrue(ServerBookmarkRules.isValidPort("65535"))
        listOf("", "0", "65536", "-1", "abc", "25565.5")
            .forEach { assertFalse("Should reject: $it", ServerBookmarkRules.isValidPort(it)) }
    }

    @Test
    fun normalizesHostWhitespaceAndCase() {
        assertEquals("play.example.net", ServerBookmarkRules.normalizedHost("  PLAY.Example.NET "))
    }
}
