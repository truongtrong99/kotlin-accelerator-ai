package com.creative.aiquiz.biz.util

import com.creative.aiquiz.biz.manage.game.MoneyLadderLevel
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [MoneyCalculator].
 */
class MoneyCalculatorTest {

    private val testMoneyLadder = listOf(
        MoneyLadderLevel(level = 1, amount = 1_000L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 2, amount = 2_000L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 3, amount = 5_000L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 4, amount = 10_000L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 5, amount = 20_000L, isSafeHaven = true, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 6, amount = 50_000L, isSafeHaven = false, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 7, amount = 100_000L, isSafeHaven = false, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 8, amount = 200_000L, isSafeHaven = false, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 9, amount = 500_000L, isSafeHaven = true, difficulty = QuestionDifficulty.HARD),
        MoneyLadderLevel(level = 10, amount = 1_000_000L, isSafeHaven = false, difficulty = QuestionDifficulty.HARD)
    )

    // ========== walkAwayAmount Tests ==========

    @Test
    fun `walkAwayAmount returns guaranteed when higher`() {
        val result = MoneyCalculator.walkAwayAmount(
            guaranteedAmount = 20_000L,
            moneyEarned = 10_000L
        )
        assertEquals(20_000L, result)
    }

    @Test
    fun `walkAwayAmount returns earned when higher`() {
        val result = MoneyCalculator.walkAwayAmount(
            guaranteedAmount = 20_000L,
            moneyEarned = 50_000L
        )
        assertEquals(50_000L, result)
    }

    @Test
    fun `walkAwayAmount returns either when equal`() {
        val result = MoneyCalculator.walkAwayAmount(
            guaranteedAmount = 20_000L,
            moneyEarned = 20_000L
        )
        assertEquals(20_000L, result)
    }

    @Test
    fun `walkAwayAmount handles zero values`() {
        assertEquals(0L, MoneyCalculator.walkAwayAmount(0L, 0L))
        assertEquals(100L, MoneyCalculator.walkAwayAmount(100L, 0L))
        assertEquals(0L, MoneyCalculator.walkAwayAmount(0L, 100L))
    }

    // ========== levelAmount Tests ==========

    @Test
    fun `levelAmount returns correct amount for valid level`() {
        assertEquals(1_000L, MoneyCalculator.levelAmount(testMoneyLadder, 0))
        assertEquals(20_000L, MoneyCalculator.levelAmount(testMoneyLadder, 4))
        assertEquals(1_000_000L, MoneyCalculator.levelAmount(testMoneyLadder, 9))
    }

    @Test
    fun `levelAmount returns null for invalid level`() {
        assertNull(MoneyCalculator.levelAmount(testMoneyLadder, -1))
        assertNull(MoneyCalculator.levelAmount(testMoneyLadder, 10))
        assertNull(MoneyCalculator.levelAmount(testMoneyLadder, 100))
    }

    @Test
    fun `levelAmount returns null for empty ladder`() {
        assertNull(MoneyCalculator.levelAmount(emptyList(), 0))
    }

    // ========== isSafeHaven Tests ==========

    @Test
    fun `isSafeHaven returns true for safe haven levels`() {
        assertTrue(MoneyCalculator.isSafeHaven(testMoneyLadder, 4))
        assertTrue(MoneyCalculator.isSafeHaven(testMoneyLadder, 8))
    }

    @Test
    fun `isSafeHaven returns false for non-safe levels`() {
        assertFalse(MoneyCalculator.isSafeHaven(testMoneyLadder, 0))
        assertFalse(MoneyCalculator.isSafeHaven(testMoneyLadder, 3))
        assertFalse(MoneyCalculator.isSafeHaven(testMoneyLadder, 9))
    }

    @Test
    fun `isSafeHaven returns false for invalid level`() {
        assertFalse(MoneyCalculator.isSafeHaven(testMoneyLadder, -1))
        assertFalse(MoneyCalculator.isSafeHaven(testMoneyLadder, 100))
        assertFalse(MoneyCalculator.isSafeHaven(emptyList(), 0))
    }

    // ========== calculateGuaranteedAmount Tests ==========

    @Test
    fun `calculateGuaranteedAmount updates to level amount at safe haven`() {
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed = 0L,
            levelAmount = 20_000L,
            isSafeHaven = true
        )
        assertEquals(20_000L, result)
    }

    @Test
    fun `calculateGuaranteedAmount keeps current at non-safe level`() {
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed = 20_000L,
            levelAmount = 50_000L,
            isSafeHaven = false
        )
        assertEquals(20_000L, result)
    }

    @Test
    fun `calculateGuaranteedAmount updates at higher safe haven`() {
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed = 20_000L,
            levelAmount = 500_000L,
            isSafeHaven = true
        )
        assertEquals(500_000L, result)
    }
}
