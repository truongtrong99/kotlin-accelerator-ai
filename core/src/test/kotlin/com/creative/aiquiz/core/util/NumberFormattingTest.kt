package com.creative.aiquiz.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberFormattingTest {

    @Test
    fun `toMoneyDisplay should format zero correctly`() {
        assertEquals("$ 0", 0L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should format small amounts without separators`() {
        assertEquals("$ 500", 500L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should format 1000 with dot separator`() {
        assertEquals("$ 1.000", 1_000L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should format 1 million with dot separators`() {
        assertEquals("$ 1.000.000", 1_000_000L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should handle very large amounts`() {
        assertEquals("$ 999.999.999", 999_999_999L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should start with dollar sign`() {
        val result = 1_000_000L.toMoneyDisplay()
        assertTrue("Should start with $ ", result.startsWith("$ "))
    }

    @Test
    fun `toMoneyDisplay should use dot as thousand separator not comma`() {
        val result = 1_000_000L.toMoneyDisplay()
        assertTrue("Should contain dot separator", result.contains("."))
        assertTrue("Should not contain comma separator", !result.contains(","))
    }

    @Test
    fun `toMoneyDisplay should be deterministic`() {
        val amount = 500_000L
        assertEquals(amount.toMoneyDisplay(), amount.toMoneyDisplay())
    }
}
