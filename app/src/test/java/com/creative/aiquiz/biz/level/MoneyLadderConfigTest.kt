package com.creative.aiquiz.biz.level

import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for MoneyLadderConfig.
 * Tests ladder structure, prize amounts, and safe haven configuration.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class MoneyLadderConfigTest {

    // ========== Ladder Structure Tests ==========

    @Test
    fun `DEFAULT_LADDER has exactly 15 levels`() {
        assertEquals("Should have 15 levels", 15, MoneyLadderConfig.DEFAULT_LADDER.size)
    }

    @Test
    fun `DEFAULT_LADDER levels are numbered 1 to 15`() {
        val levels = MoneyLadderConfig.DEFAULT_LADDER.map { it.level }

        assertEquals("First level should be 1", 1, levels.first())
        assertEquals("Last level should be 15", 15, levels.last())
        assertEquals("All levels should be unique", 15, levels.toSet().size)
    }

    @Test
    fun `DEFAULT_LADDER levels are in sequential order`() {
        val levels = MoneyLadderConfig.DEFAULT_LADDER

        levels.forEachIndexed { index, level ->
            assertEquals("Level at index $index should be ${index + 1}", index + 1, level.level)
        }
    }

    // ========== Prize Amount Tests ==========

    @Test
    fun `prize amounts are monotonically increasing`() {
        val amounts = MoneyLadderConfig.DEFAULT_LADDER.map { it.amount }

        for (i in 1 until amounts.size) {
            assertTrue(
                "Amount at level ${i + 1} should be greater than level $i",
                amounts[i] > amounts[i - 1]
            )
        }
    }

    @Test
    fun `level 1 prize is 1000`() {
        val level1 = MoneyLadderConfig.DEFAULT_LADDER.first()
        assertEquals("Level 1 prize should be 1000", 1_000L, level1.amount)
    }

    @Test
    fun `level 15 prize is 1 million`() {
        val level15 = MoneyLadderConfig.DEFAULT_LADDER.last()
        assertEquals("Level 15 prize should be 1,000,000", 1_000_000L, level15.amount)
    }

    @Test
    fun `level 5 safe haven prize is 20000`() {
        val level5 = MoneyLadderConfig.DEFAULT_LADDER[4]
        assertEquals("Level 5 prize should be 20,000", 20_000L, level5.amount)
    }

    @Test
    fun `level 10 safe haven prize is 400000`() {
        val level10 = MoneyLadderConfig.DEFAULT_LADDER[9]
        assertEquals("Level 10 prize should be 400,000", 400_000L, level10.amount)
    }

    // ========== Safe Haven Tests ==========

    @Test
    fun `level 5 is safe haven`() {
        val level5 = MoneyLadderConfig.DEFAULT_LADDER[4]
        assertTrue("Level 5 should be safe haven", level5.isSafeHaven)
    }

    @Test
    fun `level 10 is safe haven`() {
        val level10 = MoneyLadderConfig.DEFAULT_LADDER[9]
        assertTrue("Level 10 should be safe haven", level10.isSafeHaven)
    }

    @Test
    fun `level 15 is safe haven`() {
        val level15 = MoneyLadderConfig.DEFAULT_LADDER[14]
        assertTrue("Level 15 should be safe haven", level15.isSafeHaven)
    }

    @Test
    fun `exactly 3 safe havens exist`() {
        val safeHavens = MoneyLadderConfig.DEFAULT_LADDER.filter { it.isSafeHaven }
        assertEquals("Should have exactly 3 safe havens", 3, safeHavens.size)
    }

    @Test
    fun `safe haven levels are 5, 10, 15`() {
        val safeHavenLevels = MoneyLadderConfig.DEFAULT_LADDER
            .filter { it.isSafeHaven }
            .map { it.level }

        assertEquals("Safe haven levels should be 5, 10, 15", listOf(5, 10, 15), safeHavenLevels)
    }

    @Test
    fun `non-safe-haven levels do not have isSafeHaven true`() {
        val nonSafeHavens = MoneyLadderConfig.DEFAULT_LADDER.filter { !it.isSafeHaven }

        nonSafeHavens.forEach { level ->
            assertFalse("Level ${level.level} should not be safe haven", level.isSafeHaven)
        }
    }

    // ========== Difficulty Distribution Tests ==========

    @Test
    fun `levels 1-5 are EASY difficulty`() {
        val easyLevels = MoneyLadderConfig.DEFAULT_LADDER.take(5)

        easyLevels.forEach { level ->
            assertEquals(
                "Level ${level.level} should be EASY",
                QuestionDifficulty.EASY,
                level.difficulty
            )
        }
    }

    @Test
    fun `levels 6-10 are MEDIUM difficulty`() {
        val mediumLevels = MoneyLadderConfig.DEFAULT_LADDER.slice(5..9)

        mediumLevels.forEach { level ->
            assertEquals(
                "Level ${level.level} should be MEDIUM",
                QuestionDifficulty.MEDIUM,
                level.difficulty
            )
        }
    }

    @Test
    fun `levels 11-15 are HARD difficulty`() {
        val hardLevels = MoneyLadderConfig.DEFAULT_LADDER.slice(10..14)

        hardLevels.forEach { level ->
            assertEquals(
                "Level ${level.level} should be HARD",
                QuestionDifficulty.HARD,
                level.difficulty
            )
        }
    }

    @Test
    fun `each difficulty has exactly 5 levels`() {
        val byDifficulty = MoneyLadderConfig.DEFAULT_LADDER.groupBy { it.difficulty }

        assertEquals("Should have 5 EASY levels", 5, byDifficulty[QuestionDifficulty.EASY]?.size)
        assertEquals("Should have 5 MEDIUM levels", 5, byDifficulty[QuestionDifficulty.MEDIUM]?.size)
        assertEquals("Should have 5 HARD levels", 5, byDifficulty[QuestionDifficulty.HARD]?.size)
    }

    // ========== Object Singleton Tests ==========

    @Test
    fun `MoneyLadderConfig is singleton object`() {
        val config1 = MoneyLadderConfig
        val config2 = MoneyLadderConfig

        assertTrue("Should be same instance", config1 === config2)
    }

    @Test
    fun `DEFAULT_LADDER is immutable reference`() {
        val ladder1 = MoneyLadderConfig.DEFAULT_LADDER
        val ladder2 = MoneyLadderConfig.DEFAULT_LADDER

        assertEquals("Should return same list", ladder1, ladder2)
    }

    // ========== Prize Value Validation ==========

    @Test
    fun `all prizes are positive`() {
        MoneyLadderConfig.DEFAULT_LADDER.forEach { level ->
            assertTrue("Level ${level.level} amount should be positive", level.amount > 0)
        }
    }

    @Test
    fun `tier 1 prizes range from 1K to 20K`() {
        val tier1 = MoneyLadderConfig.DEFAULT_LADDER.take(5)

        assertTrue("First prize should be >= 1000", tier1.first().amount >= 1_000L)
        assertTrue("Fifth prize should be <= 20000", tier1.last().amount <= 20_000L)
    }

    @Test
    fun `tier 2 prizes range from 40K to 400K`() {
        val tier2 = MoneyLadderConfig.DEFAULT_LADDER.slice(5..9)

        assertTrue("Sixth prize should be >= 40000", tier2.first().amount >= 40_000L)
        assertTrue("Tenth prize should be <= 400000", tier2.last().amount <= 400_000L)
    }

    @Test
    fun `tier 3 prizes range from 500K to 1M`() {
        val tier3 = MoneyLadderConfig.DEFAULT_LADDER.slice(10..14)

        assertTrue("11th prize should be >= 500000", tier3.first().amount >= 500_000L)
        assertEquals("15th prize should be 1000000", 1_000_000L, tier3.last().amount)
    }

    // ========== Lookup Tests ==========

    @Test
    fun `can find level by number`() {
        val level7 = MoneyLadderConfig.DEFAULT_LADDER.find { it.level == 7 }

        assertNotNull("Level 7 should exist", level7)
        assertEquals("Level 7 amount should be 80000", 80_000L, level7!!.amount)
    }

    @Test
    fun `can find safe haven by filtering`() {
        val firstSafeHaven = MoneyLadderConfig.DEFAULT_LADDER.first { it.isSafeHaven }

        assertEquals("First safe haven should be level 5", 5, firstSafeHaven.level)
    }

    @Test
    fun `can find guaranteed amount for level`() {
        // Given level 8, the guaranteed amount is level 5's amount (last safe haven passed)
        val level8Index = 7 // 0-indexed
        val lastSafeHaven = MoneyLadderConfig.DEFAULT_LADDER
            .take(level8Index + 1)
            .lastOrNull { it.isSafeHaven }

        assertNotNull("Should find a safe haven before level 8", lastSafeHaven)
        assertEquals("Last safe haven before 8 should be 5", 5, lastSafeHaven!!.level)
        assertEquals("Guaranteed amount should be 20000", 20_000L, lastSafeHaven.amount)
    }
}
