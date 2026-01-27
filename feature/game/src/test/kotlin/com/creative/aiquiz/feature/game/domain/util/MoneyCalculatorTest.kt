package com.creative.aiquiz.feature.game.domain.util

import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.feature.game.domain.manage.MoneyLadderLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class MoneyCalculatorTest {

    // region Test Data
    private val mockMoneyLadder = listOf(
        MoneyLadderLevel(level = 1, amount = 100L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 2, amount = 200L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 3, amount = 300L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 4, amount = 500L, isSafeHaven = false, difficulty = QuestionDifficulty.EASY),
        MoneyLadderLevel(level = 5, amount = 1000L, isSafeHaven = true, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 6, amount = 2000L, isSafeHaven = false, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 7, amount = 4000L, isSafeHaven = false, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 8, amount = 8000L, isSafeHaven = false, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 9, amount = 16000L, isSafeHaven = false, difficulty = QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(level = 10, amount = 32000L, isSafeHaven = true, difficulty = QuestionDifficulty.HARD),
        MoneyLadderLevel(level = 11, amount = 64000L, isSafeHaven = false, difficulty = QuestionDifficulty.HARD),
        MoneyLadderLevel(level = 12, amount = 125000L, isSafeHaven = false, difficulty = QuestionDifficulty.HARD),
        MoneyLadderLevel(level = 13, amount = 250000L, isSafeHaven = false, difficulty = QuestionDifficulty.HARD),
        MoneyLadderLevel(level = 14, amount = 500000L, isSafeHaven = false, difficulty = QuestionDifficulty.HARD),
        MoneyLadderLevel(level = 15, amount = 1000000L, isSafeHaven = false, difficulty = QuestionDifficulty.HARD)
    )
    // endregion

    // region walkAwayAmount Tests
    @Test
    fun `walkAwayAmount when moneyEarned greater than guaranteed then returns moneyEarned`() {
        // Given
        val guaranteedAmount = 1000L
        val moneyEarned = 5000L

        // When
        val result = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)

        // Then
        assertEquals(5000L, result)
    }

    @Test
    fun `walkAwayAmount when guaranteed greater than moneyEarned then returns guaranteed`() {
        // Given
        val guaranteedAmount = 5000L
        val moneyEarned = 1000L

        // When
        val result = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)

        // Then
        assertEquals(5000L, result)
    }

    @Test
    fun `walkAwayAmount when guaranteed equals moneyEarned then returns guaranteed`() {
        // Given
        val guaranteedAmount = 5000L
        val moneyEarned = 5000L

        // When
        val result = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)

        // Then
        assertEquals(5000L, result)
    }

    @Test
    fun `walkAwayAmount when guaranteed is zero then returns zero`() {
        // Given
        val guaranteedAmount = 0L
        val moneyEarned = 5000L

        // When
        val result = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)

        // Then
        assertEquals(0L, result)
    }

    @Test
    fun `walkAwayAmount when both guaranteed and moneyEarned are zero then returns zero`() {
        // Given
        val guaranteedAmount = 0L
        val moneyEarned = 0L

        // When
        val result = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)

        // Then
        assertEquals(0L, result)
    }

    @Test
    fun `walkAwayAmount when guaranteed is negative then returns zero`() {
        // Given
        val guaranteedAmount = -1000L
        val moneyEarned = 5000L

        // When
        val result = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)

        // Then
        assertEquals(0L, result)
    }
    // endregion

    // region levelAmount Tests
    @Test
    fun `levelAmount when valid index then returns amount`() {
        // Given
        val level = 0

        // When
        val result = MoneyCalculator.levelAmount(mockMoneyLadder, level)

        // Then
        assertEquals(100L, result)
    }

    @Test
    fun `levelAmount when valid middle index then returns correct amount`() {
        // Given
        val level = 4 // Safe haven level with 1000L

        // When
        val result = MoneyCalculator.levelAmount(mockMoneyLadder, level)

        // Then
        assertEquals(1000L, result)
    }

    @Test
    fun `levelAmount when valid last index then returns amount`() {
        // Given
        val level = 14 // Last level

        // When
        val result = MoneyCalculator.levelAmount(mockMoneyLadder, level)

        // Then
        assertEquals(1000000L, result)
    }

    @Test
    fun `levelAmount when invalid negative index then returns null`() {
        // Given
        val level = -1

        // When
        val result = MoneyCalculator.levelAmount(mockMoneyLadder, level)

        // Then
        assertNull(result)
    }

    @Test
    fun `levelAmount when invalid positive index then returns null`() {
        // Given
        val level = 20

        // When
        val result = MoneyCalculator.levelAmount(mockMoneyLadder, level)

        // Then
        assertNull(result)
    }

    @Test
    fun `levelAmount when empty list then returns null`() {
        // Given
        val emptyList = emptyList<MoneyLadderLevel>()
        val level = 0

        // When
        val result = MoneyCalculator.levelAmount(emptyList, level)

        // Then
        assertNull(result)
    }
    // endregion

    // region isSafeHaven Tests
    @Test
    fun `isSafeHaven when level is safe haven then returns true`() {
        // Given
        val level = 4 // Level 5 (1000L) is safe haven

        // When
        val result = MoneyCalculator.isSafeHaven(mockMoneyLadder, level)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isSafeHaven when level is second safe haven then returns true`() {
        // Given
        val level = 9 // Level 10 (32000L) is safe haven

        // When
        val result = MoneyCalculator.isSafeHaven(mockMoneyLadder, level)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isSafeHaven when level is not safe haven then returns false`() {
        // Given
        val level = 0 // Level 1 is not safe haven

        // When
        val result = MoneyCalculator.isSafeHaven(mockMoneyLadder, level)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isSafeHaven when invalid negative index then returns false`() {
        // Given
        val level = -1

        // When
        val result = MoneyCalculator.isSafeHaven(mockMoneyLadder, level)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isSafeHaven when invalid positive index then returns false`() {
        // Given
        val level = 20

        // When
        val result = MoneyCalculator.isSafeHaven(mockMoneyLadder, level)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isSafeHaven when empty list then returns false`() {
        // Given
        val emptyList = emptyList<MoneyLadderLevel>()
        val level = 0

        // When
        val result = MoneyCalculator.isSafeHaven(emptyList, level)

        // Then
        assertFalse(result)
    }
    // endregion

    // region calculateGuaranteedAmount Tests
    @Test
    fun `calculateGuaranteedAmount when isSafeHaven true then returns levelAmount`() {
        // Given
        val currentGuaranteed = 1000L
        val levelAmount = 5000L
        val isSafeHaven = true

        // When
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed,
            levelAmount,
            isSafeHaven
        )

        // Then
        assertEquals(5000L, result)
    }

    @Test
    fun `calculateGuaranteedAmount when isSafeHaven false then returns currentGuaranteed`() {
        // Given
        val currentGuaranteed = 1000L
        val levelAmount = 5000L
        val isSafeHaven = false

        // When
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed,
            levelAmount,
            isSafeHaven
        )

        // Then
        assertEquals(1000L, result)
    }

    @Test
    fun `calculateGuaranteedAmount when isSafeHaven true and currentGuaranteed is zero then returns levelAmount`() {
        // Given
        val currentGuaranteed = 0L
        val levelAmount = 1000L
        val isSafeHaven = true

        // When
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed,
            levelAmount,
            isSafeHaven
        )

        // Then
        assertEquals(1000L, result)
    }

    @Test
    fun `calculateGuaranteedAmount when isSafeHaven false and levelAmount greater than currentGuaranteed then returns currentGuaranteed`() {
        // Given
        val currentGuaranteed = 1000L
        val levelAmount = 10000L
        val isSafeHaven = false

        // When
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed,
            levelAmount,
            isSafeHaven
        )

        // Then
        assertEquals(1000L, result)
    }

    @Test
    fun `calculateGuaranteedAmount when isSafeHaven true and levelAmount is zero then returns zero`() {
        // Given
        val currentGuaranteed = 5000L
        val levelAmount = 0L
        val isSafeHaven = true

        // When
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed,
            levelAmount,
            isSafeHaven
        )

        // Then
        assertEquals(0L, result)
    }

    @Test
    fun `calculateGuaranteedAmount when isSafeHaven false and currentGuaranteed is zero then returns zero`() {
        // Given
        val currentGuaranteed = 0L
        val levelAmount = 5000L
        val isSafeHaven = false

        // When
        val result = MoneyCalculator.calculateGuaranteedAmount(
            currentGuaranteed,
            levelAmount,
            isSafeHaven
        )

        // Then
        assertEquals(0L, result)
    }
    // endregion
}
