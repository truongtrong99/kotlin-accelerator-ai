package com.creative.aiquiz.feature.game.domain.manage

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class GamePhaseTransitionsTest {

    // region isValid - NotStarted Transitions

    @Test
    fun `isValid when NotStarted to Loaded then returns true`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.Loaded

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when NotStarted to Playing then returns false`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.Playing

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when NotStarted to Answered then returns false`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.Answered(
            selectedAnswer = "A",
            isCorrect = true,
            revealState = AnswerRevealState.PENDING
        )

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when NotStarted to GameOver then returns false`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.GameOver(finalAmount = 0L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when NotStarted to Victory then returns false`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.Victory(totalAmount = 1000000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    // endregion

    // region isValid - Loaded Transitions

    @Test
    fun `isValid when Loaded to Playing then returns true`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.Playing

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Loaded to NotStarted then returns true`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.NotStarted

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Loaded to Answered then returns false`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.Answered(
            selectedAnswer = "B",
            isCorrect = false,
            revealState = AnswerRevealState.REVEALED
        )

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Loaded to GameOver then returns false`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.GameOver(finalAmount = 5000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Loaded to Victory then returns false`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.Victory(totalAmount = 1000000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    // endregion

    // region isValid - Playing Transitions

    @Test
    fun `isValid when Playing to Answered then returns true`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.Answered(
            selectedAnswer = "C",
            isCorrect = true,
            revealState = AnswerRevealState.PENDING
        )

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Playing to Victory then returns true`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.Victory(totalAmount = 500000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Playing to GameOver then returns false`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.GameOver(finalAmount = 10000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Playing to NotStarted then returns false`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.NotStarted

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Playing to Loaded then returns false`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.Loaded

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    // endregion

    // region isValid - Answered Transitions

    @Test
    fun `isValid when Answered to Answered then returns true`() {
        // Given
        val from = GamePhase.Answered(
            selectedAnswer = "A",
            isCorrect = true,
            revealState = AnswerRevealState.PENDING
        )
        val to = GamePhase.Answered(
            selectedAnswer = "A",
            isCorrect = true,
            revealState = AnswerRevealState.REVEALED
        )

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Answered to Playing then returns true`() {
        // Given
        val from = GamePhase.Answered(
            selectedAnswer = "B",
            isCorrect = true,
            revealState = AnswerRevealState.REVEALED
        )
        val to = GamePhase.Playing

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Answered to GameOver then returns true`() {
        // Given
        val from = GamePhase.Answered(
            selectedAnswer = "D",
            isCorrect = false,
            revealState = AnswerRevealState.REVEALED
        )
        val to = GamePhase.GameOver(finalAmount = 25000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Answered to Victory then returns true`() {
        // Given
        val from = GamePhase.Answered(
            selectedAnswer = "A",
            isCorrect = true,
            revealState = AnswerRevealState.REVEALED
        )
        val to = GamePhase.Victory(totalAmount = 1000000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Answered to NotStarted then returns false`() {
        // Given
        val from = GamePhase.Answered(
            selectedAnswer = "C",
            isCorrect = true,
            revealState = AnswerRevealState.REVEALED
        )
        val to = GamePhase.NotStarted

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Answered to Loaded then returns false`() {
        // Given
        val from = GamePhase.Answered(
            selectedAnswer = "B",
            isCorrect = false,
            revealState = AnswerRevealState.PENDING
        )
        val to = GamePhase.Loaded

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    // endregion

    // region isValid - GameOver Transitions

    @Test
    fun `isValid when GameOver to NotStarted then returns true`() {
        // Given
        val from = GamePhase.GameOver(finalAmount = 50000L)
        val to = GamePhase.NotStarted

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when GameOver to Loaded then returns false`() {
        // Given
        val from = GamePhase.GameOver(finalAmount = 0L)
        val to = GamePhase.Loaded

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when GameOver to Playing then returns false`() {
        // Given
        val from = GamePhase.GameOver(finalAmount = 10000L)
        val to = GamePhase.Playing

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when GameOver to Victory then returns false`() {
        // Given
        val from = GamePhase.GameOver(finalAmount = 25000L)
        val to = GamePhase.Victory(totalAmount = 1000000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    // endregion

    // region isValid - Victory Transitions

    @Test
    fun `isValid when Victory to NotStarted then returns true`() {
        // Given
        val from = GamePhase.Victory(totalAmount = 1000000L)
        val to = GamePhase.NotStarted

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertTrue(result)
    }

    @Test
    fun `isValid when Victory to Loaded then returns false`() {
        // Given
        val from = GamePhase.Victory(totalAmount = 500000L)
        val to = GamePhase.Loaded

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Victory to Playing then returns false`() {
        // Given
        val from = GamePhase.Victory(totalAmount = 750000L)
        val to = GamePhase.Playing

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Victory to GameOver then returns false`() {
        // Given
        val from = GamePhase.Victory(totalAmount = 1000000L)
        val to = GamePhase.GameOver(finalAmount = 0L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    // endregion

    // region validate

    @Test
    fun `validate when valid transition then does not throw`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.Loaded

        // When/Then - no exception thrown
        GamePhaseTransitions.validate(from, to)
    }

    @Test
    fun `validate when valid Loaded to Playing transition then does not throw`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.Playing

        // When/Then - no exception thrown
        GamePhaseTransitions.validate(from, to)
    }

    @Test
    fun `validate when valid Playing to Answered transition then does not throw`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.Answered(
            selectedAnswer = "A",
            isCorrect = true,
            revealState = AnswerRevealState.PENDING
        )

        // When/Then - no exception thrown
        GamePhaseTransitions.validate(from, to)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate when invalid NotStarted to Playing transition then throws IllegalArgumentException`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.Playing

        // When
        GamePhaseTransitions.validate(from, to)

        // Then - exception thrown
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate when invalid Victory to Playing transition then throws IllegalArgumentException`() {
        // Given
        val from = GamePhase.Victory(totalAmount = 1000000L)
        val to = GamePhase.Playing

        // When
        GamePhaseTransitions.validate(from, to)

        // Then - exception thrown
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate when invalid Playing to GameOver transition then throws IllegalArgumentException`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.GameOver(finalAmount = 50000L)

        // When
        GamePhaseTransitions.validate(from, to)

        // Then - exception thrown
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate when invalid Loaded to GameOver transition then throws IllegalArgumentException`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.GameOver(finalAmount = 0L)

        // When
        GamePhaseTransitions.validate(from, to)

        // Then - exception thrown
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate when invalid GameOver to Playing transition then throws IllegalArgumentException`() {
        // Given
        val from = GamePhase.GameOver(finalAmount = 25000L)
        val to = GamePhase.Playing

        // When
        GamePhaseTransitions.validate(from, to)

        // Then - exception thrown
    }

    // endregion

    // region Edge Cases - Self Transitions

    @Test
    fun `isValid when NotStarted to NotStarted then returns false`() {
        // Given
        val from = GamePhase.NotStarted
        val to = GamePhase.NotStarted

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Loaded to Loaded then returns false`() {
        // Given
        val from = GamePhase.Loaded
        val to = GamePhase.Loaded

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Playing to Playing then returns false`() {
        // Given
        val from = GamePhase.Playing
        val to = GamePhase.Playing

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when GameOver to GameOver then returns false`() {
        // Given
        val from = GamePhase.GameOver(finalAmount = 10000L)
        val to = GamePhase.GameOver(finalAmount = 10000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    @Test
    fun `isValid when Victory to Victory then returns false`() {
        // Given
        val from = GamePhase.Victory(totalAmount = 1000000L)
        val to = GamePhase.Victory(totalAmount = 500000L)

        // When
        val result = GamePhaseTransitions.isValid(from, to)

        // Then
        assertFalse(result)
    }

    // endregion
}
