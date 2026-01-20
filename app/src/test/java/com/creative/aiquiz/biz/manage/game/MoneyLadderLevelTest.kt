package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for MoneyLadderLevel data class.
 * Tests level constraints, validation, and data class behavior.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class MoneyLadderLevelTest {

    // ========== Constructor Validation Tests ==========

    @Test
    fun `constructor accepts valid level 1`() {
        val level = MoneyLadderLevel(1, 1000L, false, QuestionDifficulty.EASY)

        assertEquals("Level should be 1", 1, level.level)
    }

    @Test
    fun `constructor accepts valid level 15`() {
        val level = MoneyLadderLevel(15, 1_000_000L, true, QuestionDifficulty.HARD)

        assertEquals("Level should be 15", 15, level.level)
    }

    @Test
    fun `constructor rejects level 0`() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyLadderLevel(0, 1000L, false, QuestionDifficulty.EASY)
        }
    }

    @Test
    fun `constructor rejects level 16`() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyLadderLevel(16, 1000L, false, QuestionDifficulty.EASY)
        }
    }

    @Test
    fun `constructor rejects negative level`() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyLadderLevel(-1, 1000L, false, QuestionDifficulty.EASY)
        }
    }

    @Test
    fun `constructor accepts zero amount`() {
        // Zero amount is valid (could be a bonus level)
        val level = MoneyLadderLevel(1, 0L, false, QuestionDifficulty.EASY)

        assertEquals("Amount should be 0", 0L, level.amount)
    }

    @Test
    fun `constructor rejects negative amount`() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyLadderLevel(1, -1000L, false, QuestionDifficulty.EASY)
        }
    }

    // ========== Default Value Tests ==========

    @Test
    fun `isSafeHaven defaults to false`() {
        val level = MoneyLadderLevel(5, 20000L, difficulty = QuestionDifficulty.EASY)

        assertFalse("Default isSafeHaven should be false", level.isSafeHaven)
    }

    // ========== Data Class Field Tests ==========

    @Test
    fun `level field is stored correctly`() {
        val level = MoneyLadderLevel(7, 80000L, false, QuestionDifficulty.MEDIUM)

        assertEquals("Level should be 7", 7, level.level)
    }

    @Test
    fun `amount field is stored correctly`() {
        val level = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)

        assertEquals("Amount should be 20000", 20000L, level.amount)
    }

    @Test
    fun `isSafeHaven field is stored correctly`() {
        val safeHaven = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val notSafe = MoneyLadderLevel(4, 10000L, false, QuestionDifficulty.EASY)

        assertTrue("isSafeHaven should be true", safeHaven.isSafeHaven)
        assertFalse("isSafeHaven should be false", notSafe.isSafeHaven)
    }

    @Test
    fun `difficulty field is stored correctly`() {
        val easy = MoneyLadderLevel(1, 1000L, false, QuestionDifficulty.EASY)
        val medium = MoneyLadderLevel(6, 40000L, false, QuestionDifficulty.MEDIUM)
        val hard = MoneyLadderLevel(11, 500000L, false, QuestionDifficulty.HARD)

        assertEquals("Should be EASY", QuestionDifficulty.EASY, easy.difficulty)
        assertEquals("Should be MEDIUM", QuestionDifficulty.MEDIUM, medium.difficulty)
        assertEquals("Should be HARD", QuestionDifficulty.HARD, hard.difficulty)
    }

    // ========== Equality Tests ==========

    @Test
    fun `equality compares all fields`() {
        val level1 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val level2 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val level3 = MoneyLadderLevel(5, 20000L, false, QuestionDifficulty.EASY)

        assertEquals("Same values should be equal", level1, level2)
        assertNotEquals("Different isSafeHaven should not be equal", level1, level3)
    }

    @Test
    fun `different levels are not equal`() {
        val level5 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val level6 = MoneyLadderLevel(6, 40000L, false, QuestionDifficulty.MEDIUM)

        assertNotEquals("Different levels should not be equal", level5, level6)
    }

    @Test
    fun `different amounts are not equal`() {
        val level1 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val level2 = MoneyLadderLevel(5, 25000L, true, QuestionDifficulty.EASY)

        assertNotEquals("Different amounts should not be equal", level1, level2)
    }

    @Test
    fun `different difficulties are not equal`() {
        val level1 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val level2 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.MEDIUM)

        assertNotEquals("Different difficulties should not be equal", level1, level2)
    }

    // ========== HashCode Tests ==========

    @Test
    fun `hashCode is consistent with equals`() {
        val level1 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val level2 = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)

        assertEquals("Equal objects should have same hashCode", level1.hashCode(), level2.hashCode())
    }

    @Test
    fun `hashCode is stable`() {
        val level = MoneyLadderLevel(10, 400000L, true, QuestionDifficulty.MEDIUM)

        val hash1 = level.hashCode()
        val hash2 = level.hashCode()

        assertEquals("HashCode should be stable", hash1, hash2)
    }

    // ========== Copy Tests ==========

    @Test
    fun `copy preserves unmodified fields`() {
        val original = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val copied = original.copy(amount = 25000L)

        assertEquals("Level should be preserved", 5, copied.level)
        assertEquals("Amount should be updated", 25000L, copied.amount)
        assertTrue("isSafeHaven should be preserved", copied.isSafeHaven)
        assertEquals("Difficulty should be preserved", QuestionDifficulty.EASY, copied.difficulty)
    }

    @Test
    fun `copy validates new level value`() {
        val original = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)

        assertThrows(IllegalArgumentException::class.java) {
            original.copy(level = 16)
        }
    }

    @Test
    fun `copy validates new amount value`() {
        val original = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)

        assertThrows(IllegalArgumentException::class.java) {
            original.copy(amount = -1000L)
        }
    }

    // ========== Boundary Tests ==========

    @Test
    fun `all valid levels 1-15 are accepted`() {
        for (level in 1..15) {
            // Should not throw
            val ladder = MoneyLadderLevel(level, 1000L * level, false, QuestionDifficulty.EASY)
            assertEquals("Level $level should be stored", level, ladder.level)
        }
    }

    @Test
    fun `large amounts are handled correctly`() {
        val level = MoneyLadderLevel(15, 1_000_000_000L, true, QuestionDifficulty.HARD)

        assertEquals("Large amount should be stored", 1_000_000_000L, level.amount)
    }

    @Test
    fun `max Long amount is handled correctly`() {
        val level = MoneyLadderLevel(15, Long.MAX_VALUE, true, QuestionDifficulty.HARD)

        assertEquals("Max Long amount should be stored", Long.MAX_VALUE, level.amount)
    }

    // ========== toString Test ==========

    @Test
    fun `toString contains all field values`() {
        val level = MoneyLadderLevel(5, 20000L, true, QuestionDifficulty.EASY)
        val string = level.toString()

        assertTrue("Should contain level", string.contains("level=5"))
        assertTrue("Should contain amount", string.contains("amount=20000"))
        assertTrue("Should contain isSafeHaven", string.contains("isSafeHaven=true"))
        assertTrue("Should contain difficulty", string.contains("EASY"))
    }
}
