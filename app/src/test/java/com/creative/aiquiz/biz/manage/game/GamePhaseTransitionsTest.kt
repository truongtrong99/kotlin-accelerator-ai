package com.creative.aiquiz.biz.manage.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [GamePhaseTransitions] state machine validation.
 */
class GamePhaseTransitionsTest {

    // ========== Valid Transitions ==========

    @Test
    fun `NotStarted to Loaded is valid`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.NotStarted,
                to = GamePhase.Loaded
            )
        )
    }

    @Test
    fun `Loaded to Playing is valid`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Loaded,
                to = GamePhase.Playing
            )
        )
    }

    @Test
    fun `Loaded to NotStarted is valid (reset)`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Loaded,
                to = GamePhase.NotStarted
            )
        )
    }

    @Test
    fun `Playing to Answered is valid`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Playing,
                to = GamePhase.Answered("A", true, AnswerRevealState.PENDING)
            )
        )
    }

    @Test
    fun `Playing to Victory is valid (walk away)`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Playing,
                to = GamePhase.Victory(20_000L)
            )
        )
    }

    @Test
    fun `Answered to Playing is valid (next question)`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Answered("A", true, AnswerRevealState.REVEALED),
                to = GamePhase.Playing
            )
        )
    }

    @Test
    fun `Answered to GameOver is valid (wrong answer)`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Answered("B", false, AnswerRevealState.REVEALED),
                to = GamePhase.GameOver(20_000L)
            )
        )
    }

    @Test
    fun `Answered to Victory is valid (last question)`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Answered("A", true, AnswerRevealState.REVEALED),
                to = GamePhase.Victory(1_000_000L)
            )
        )
    }

    @Test
    fun `GameOver to NotStarted is valid (restart)`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.GameOver(20_000L),
                to = GamePhase.NotStarted
            )
        )
    }

    @Test
    fun `Victory to NotStarted is valid (restart)`() {
        assertTrue(
            GamePhaseTransitions.isValid(
                from = GamePhase.Victory(1_000_000L),
                to = GamePhase.NotStarted
            )
        )
    }

    // ========== Invalid Transitions ==========

    @Test
    fun `NotStarted to Playing is invalid (must load first)`() {
        assertFalse(
            GamePhaseTransitions.isValid(
                from = GamePhase.NotStarted,
                to = GamePhase.Playing
            )
        )
    }

    @Test
    fun `Playing to GameOver is invalid (must answer first)`() {
        assertFalse(
            GamePhaseTransitions.isValid(
                from = GamePhase.Playing,
                to = GamePhase.GameOver(0L)
            )
        )
    }

    @Test
    fun `GameOver to Playing is invalid (must restart)`() {
        assertFalse(
            GamePhaseTransitions.isValid(
                from = GamePhase.GameOver(0L),
                to = GamePhase.Playing
            )
        )
    }

    @Test
    fun `Victory to Playing is invalid (must restart)`() {
        assertFalse(
            GamePhaseTransitions.isValid(
                from = GamePhase.Victory(1_000_000L),
                to = GamePhase.Playing
            )
        )
    }

    @Test
    fun `Answered to Loaded is invalid`() {
        assertFalse(
            GamePhaseTransitions.isValid(
                from = GamePhase.Answered("A", true, AnswerRevealState.REVEALED),
                to = GamePhase.Loaded
            )
        )
    }

    // ========== validate() Exception Tests ==========

    @Test
    fun `validate does not throw for valid transition`() {
        // Should not throw
        GamePhaseTransitions.validate(
            from = GamePhase.NotStarted,
            to = GamePhase.Loaded
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `validate throws for invalid transition`() {
        GamePhaseTransitions.validate(
            from = GamePhase.NotStarted,
            to = GamePhase.Playing
        )
    }
}
