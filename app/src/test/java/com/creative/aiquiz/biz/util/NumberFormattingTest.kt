package com.creative.aiquiz.biz.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for NumberFormatting extension functions.
 *
 * Created by dan on 07/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class NumberFormattingTest {

    // ========== Basic Formatting Tests ==========

    @Test
    fun `toMoneyDisplay should format zero correctly`() {
        // Arrange
        val amount = 0L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 0", result)
    }

    @Test
    fun `toMoneyDisplay should format small amounts without separators`() {
        // Arrange
        val amount = 500L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 500", result)
    }

    @Test
    fun `toMoneyDisplay should format 1000 with dot separator`() {
        // Arrange
        val amount = 1_000L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 1.000", result)
    }

    @Test
    fun `toMoneyDisplay should format 10000 with dot separator`() {
        // Arrange
        val amount = 10_000L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 10.000", result)
    }

    @Test
    fun `toMoneyDisplay should format 100000 with dot separator`() {
        // Arrange
        val amount = 100_000L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 100.000", result)
    }

    @Test
    fun `toMoneyDisplay should format 1 million with dot separators`() {
        // Arrange
        val amount = 1_000_000L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 1.000.000", result)
    }

    // ========== Game-Specific Amount Tests (Money Ladder Values) ==========

    @Test
    fun `toMoneyDisplay should format level 1 amount correctly`() {
        assertEquals("$ 1.000", 1_000L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should format level 2 amount correctly`() {
        assertEquals("$ 2.000", 2_000L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should format level 5 safe haven amount correctly`() {
        assertEquals("$ 20.000", 20_000L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should format level 10 safe haven amount correctly`() {
        assertEquals("$ 400.000", 400_000L.toMoneyDisplay())
    }

    @Test
    fun `toMoneyDisplay should format level 15 victory amount correctly`() {
        assertEquals("$ 1.000.000", 1_000_000L.toMoneyDisplay())
    }

    // ========== Edge Cases ==========

    @Test
    fun `toMoneyDisplay should handle very large amounts`() {
        // Arrange
        val amount = 999_999_999L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 999.999.999", result)
    }

    @Test
    fun `toMoneyDisplay should handle amounts just under 1000`() {
        // Arrange
        val amount = 999L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 999", result)
    }

    @Test
    fun `toMoneyDisplay should handle single digit amounts`() {
        // Arrange
        val amount = 5L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 5", result)
    }

    @Test
    fun `toMoneyDisplay should handle two digit amounts`() {
        // Arrange
        val amount = 50L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertEquals("$ 50", result)
    }

    // ========== Output Format Verification ==========

    @Test
    fun `toMoneyDisplay should start with dollar sign`() {
        // Arrange
        val amount = 1_000_000L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertTrue("Should start with $ ", result.startsWith("$ "))
    }

    @Test
    fun `toMoneyDisplay should use dot as thousand separator not comma`() {
        // Arrange
        val amount = 1_000_000L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertTrue("Should contain dot separator", result.contains("."))
        assertTrue("Should not contain comma separator", !result.contains(","))
    }

    @Test
    fun `toMoneyDisplay should not contain decimal cents`() {
        // Arrange
        val amount = 1_000L

        // Act
        val result = amount.toMoneyDisplay()

        // Assert
        assertTrue("Should not end with .00", !result.endsWith(".00"))
    }

    // ========== Consistency Tests ==========

    @Test
    fun `toMoneyDisplay should be deterministic`() {
        // Arrange
        val amount = 500_000L

        // Act
        val result1 = amount.toMoneyDisplay()
        val result2 = amount.toMoneyDisplay()
        val result3 = amount.toMoneyDisplay()

        // Assert
        assertEquals(result1, result2)
        assertEquals(result2, result3)
    }

    @Test
    fun `toMoneyDisplay should maintain ordering`() {
        // Arrange
        val amounts = listOf(1_000L, 10_000L, 100_000L, 1_000_000L)

        // Act
        val formatted = amounts.map { it.toMoneyDisplay() }

        // Assert - longer formatted strings = larger amounts (excluding $ sign)
        for (i in 0 until formatted.size - 1) {
            assertTrue(
                "Larger amounts should have longer display: ${formatted[i]} vs ${formatted[i + 1]}",
                formatted[i].length <= formatted[i + 1].length
            )
        }
    }
}
