package com.zenyx.launcher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionProfileRulesTest {
    @Test
    fun acceptsReleaseAndSnapshotVersionIds() {
        assertTrue(VersionProfileRules.isValidVersion("1.21.4"))
        assertTrue(VersionProfileRules.isValidVersion("1.20"))
        assertTrue(VersionProfileRules.isValidVersion("24w14a"))
    }

    @Test
    fun rejectsMalformedVersionIds() {
        listOf("", "latest", "1", "1.21.4.5", "1.21-beta", "24w1a").forEach {
            assertFalse("Should reject: $it", VersionProfileRules.isValidVersion(it))
        }
    }

    @Test
    fun validatesProfileNamesAndLoaderLabels() {
        assertTrue(VersionProfileRules.isValidName("Survival 1"))
        assertFalse(VersionProfileRules.isValidName("ab"))
        assertFalse(VersionProfileRules.isValidName("bad/name"))
        assertTrue(VersionProfileRules.isValidLoader("Fabric"))
        assertTrue(VersionProfileRules.isValidLoader("NeoForge"))
        assertFalse(VersionProfileRules.isValidLoader("1Forge"))
    }
}
