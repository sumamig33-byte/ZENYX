package com.zenyx.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalProfileRulesTest {
    @Test
    fun acceptsNamesWithinAllowedLengthAndCharacters() {
        assertTrue(LocalProfileRules.isValidName("Zen"))
        assertTrue(LocalProfileRules.isValidName("Player_123"))
        assertTrue(LocalProfileRules.isValidName("A".repeat(16)))
    }

    @Test
    fun rejectsNamesOutsideAllowedLengthOrCharacterSet() {
        assertFalse(LocalProfileRules.isValidName(""))
        assertFalse(LocalProfileRules.isValidName("AB"))
        assertFalse(LocalProfileRules.isValidName("A".repeat(17)))
        assertFalse(LocalProfileRules.isValidName("Player Name"))
        assertFalse(LocalProfileRules.isValidName("玩家123"))
        assertFalse(LocalProfileRules.isValidName("name-1"))
    }

    @Test
    fun sanitizesInputToAsciiLettersDigitsAndUnderscores() {
        assertEquals("Player_123", LocalProfileRules.sanitizeInput("Player_123"))
        assertEquals("Player", LocalProfileRules.sanitizeInput("玩家Player!"))
        assertEquals(16, LocalProfileRules.sanitizeInput("A".repeat(20)).length)
    }
}
