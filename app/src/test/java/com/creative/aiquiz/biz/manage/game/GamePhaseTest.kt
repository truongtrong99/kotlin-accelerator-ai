package com.creative.aiquiz.biz.manage.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for GamePhase sealed class hierarchy.
 * Tests all game phase states and their properties.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class GamePhaseTest {

    // ========== NotStarted Tests ==========

    @Test
    fun `NotStarted is singleton object`() {
        // Given/When
        val phase1 = GamePhase.NotStarted
        val phase2 = GamePhase.NotStarted

        // Then
        assertTrue("NotStarted should be same instance", phase1 === phase2)
    }

    @Test
    fun `NotStarted is a GamePhase subtype`() {
        // Given
        val phase: GamePhase = GamePhase.NotStarted

        // Then
        assertTrue("NotStarted should be GamePhase", phase is GamePhase)
        assertTrue("NotStarted should be GamePhase.NotStarted", phase is GamePhase.NotStarted)
    }

    // ========== Loaded Tests ==========

    @Test
    fun `Loaded is singleton object`() {
        // Given/When
        val phase1 = GamePhase.Loaded
        val phase2 = GamePhase.Loaded

        // Then
        assertTrue("Loaded should be same instance", phase1 === phase2)
    }

    @Test
    fun `Loaded is distinct from NotStarted`() {
        // Given
        val loaded = GamePhase.Loaded
        val notStarted = GamePhase.NotStarted

        // Then
        assertNotEquals("Loaded should not equal NotStarted", loaded, notStarted)
    }

    // ========== Playing Tests ==========

    @Test
    fun `Playing is singleton object`() {
        // Given/When
        val phase1 = GamePhase.Playing
        val phase2 = GamePhase.Playing

        // Then
        assertTrue("Playing should be same instance", phase1 === phase2)
    }

    @Test
    fun `Playing is the active game state`() {
        // Given
        val phase: GamePhase = GamePhase.Playing

        // Then
        assertTrue("Should be Playing type", phase is GamePhase.Playing)
    }

    // ========== Answered Tests ==========

    @Test
    fun `Answered stores selectedAnswer correctly`() {
        // When
        val phase = GamePhase.Answered(
            selectedAnswer = "Paris",
            isCorrect = true,
            revealState = AnswerRevealState.PENDING
        )

        // Then
        assertEquals("Selected answer should be stored", "Paris", phase.selectedAnswer)
    }

    @Test
    fun `Answered stores isCorrect true`() {
        // When
        val phase = GamePhase.Answered(
            selectedAnswer = "Paris",
            isCorrect = true,
            revealState = AnswerRevealState.PENDING
        )

        // Then
        assertTrue("isCorrect should be true", phase.isCorrect)
    }

    @Test
    fun `Answered stores isCorrect false`() {
        // When
        val phase = GamePhase.Answered(
            selectedAnswer = "London",
            isCorrect = false,
            revealState = AnswerRevealState.PENDING
        )

        // Then
        assertFalse("isCorrect should be false", phase.isCorrect)
    }

    @Test
    fun `Answered stores revealState`() {
        // Given
        val states = listOf(
            AnswerRevealState.PENDING,
            AnswerRevealState.REVEALED
        )

        // Then
        states.forEach { state ->
            val phase = GamePhase.Answered("A", true, state)
            assertEquals("Reveal state should be $state", state, phase.revealState)
        }
    }

    @Test
    fun `Answered equality compares all fields`() {
        // Given
        val phase1 = GamePhase.Answered("A", true, AnswerRevealState.PENDING)
        val phase2 = GamePhase.Answered("A", true, AnswerRevealState.PENDING)
        val phase3 = GamePhase.Answered("B", true, AnswerRevealState.PENDING)
        val phase4 = GamePhase.Answered("A", false, AnswerRevealState.PENDING)
        val phase5 = GamePhase.Answered("A", true, AnswerRevealState.REVEALED)

        // Then
        assertEquals("Same values should be equal", phase1, phase2)
        assertNotEquals("Different answer should not be equal", phase1, phase3)
        assertNotEquals("Different correctness should not be equal", phase1, phase4)
        assertNotEquals("Different reveal state should not be equal", phase1, phase5)
    }

    @Test
    fun `Answered handles special characters in answer`() {
        // When
        val phase = GamePhase.Answered(
            selectedAnswer = "Test \"quoted\" answer",
            isCorrect = true,
            revealState = AnswerRevealState.PENDING
        )

        // Then
        assertEquals("Special chars should be preserved", "Test \"quoted\" answer", phase.selectedAnswer)
    }

    // ========== GameOver Tests ==========

    @Test
    fun `GameOver stores finalAmount`() {
        // When
        val phase = GamePhase.GameOver(32000L)

        // Then
        assertEquals("Final amount should be stored", 32000L, phase.finalAmount)
    }

    @Test
    fun `GameOver handles zero amount`() {
        // When
        val phase = GamePhase.GameOver(0L)

        // Then
        assertEquals("Zero amount should be valid", 0L, phase.finalAmount)
    }

    @Test
    fun `GameOver handles large amount`() {
        // When
        val phase = GamePhase.GameOver(1_000_000L)

        // Then
        assertEquals("Million should be stored", 1_000_000L, phase.finalAmount)
    }

    @Test
    fun `GameOver equality is by value`() {
        // Given
        val phase1 = GamePhase.GameOver(50000L)
        val phase2 = GamePhase.GameOver(50000L)
        val phase3 = GamePhase.GameOver(100000L)

        // Then
        assertEquals("Same amount should be equal", phase1, phase2)
        assertNotEquals("Different amounts should not be equal", phase1, phase3)
    }

    // ========== Victory Tests ==========

    @Test
    fun `Victory stores totalAmount`() {
        // When
        val phase = GamePhase.Victory(1_000_000L)

        // Then
        assertEquals("Total amount should be stored", 1_000_000L, phase.totalAmount)
    }

    @Test
    fun `Victory handles partial winnings`() {
        // When - walk away scenario
        val phase = GamePhase.Victory(125000L)

        // Then
        assertEquals("Walk away amount should be stored", 125000L, phase.totalAmount)
    }

    @Test
    fun `Victory equality is by value`() {
        // Given
        val phase1 = GamePhase.Victory(500000L)
        val phase2 = GamePhase.Victory(500000L)
        val phase3 = GamePhase.Victory(1000000L)

        // Then
        assertEquals("Same amount should be equal", phase1, phase2)
        assertNotEquals("Different amounts should not be equal", phase1, phase3)
    }

    @Test
    fun `Victory and GameOver are distinct even with same amount`() {
        // Given
        val victory = GamePhase.Victory(50000L)
        val gameOver = GamePhase.GameOver(50000L)

        // Then
        assertNotEquals("Victory should not equal GameOver", victory, gameOver)
        assertTrue("Should be Victory type", victory is GamePhase.Victory)
        assertTrue("Should be GameOver type", gameOver is GamePhase.GameOver)
    }

    // ========== Sealed Class Exhaustiveness Tests ==========

    @Test
    fun `when expression covers all GamePhase types`() {
        // Given
        val phases = listOf(
            GamePhase.NotStarted,
            GamePhase.Loaded,
            GamePhase.Playing,
            GamePhase.Answered("A", true, AnswerRevealState.PENDING),
            GamePhase.GameOver(0L),
            GamePhase.Victory(1000000L)
        )

        // When/Then - This compiles only if all cases are covered
        phases.forEach { phase ->
            val name = when (phase) {
                is GamePhase.NotStarted -> "not_started"
                is GamePhase.Loaded -> "loaded"
                is GamePhase.Playing -> "playing"
                is GamePhase.Answered -> "answered"
                is GamePhase.GameOver -> "game_over"
                is GamePhase.Victory -> "victory"
            }
            assertTrue("Name should not be empty", name.isNotEmpty())
        }
    }

    @Test
    fun `all phase types can be assigned to GamePhase`() {
        // Given - Polymorphism test
        val phases: List<GamePhase> = listOf(
            GamePhase.NotStarted,
            GamePhase.Loaded,
            GamePhase.Playing,
            GamePhase.Answered("A", true, AnswerRevealState.PENDING),
            GamePhase.GameOver(0L),
            GamePhase.Victory(1000000L)
        )

        // Then
        assertEquals("Should have 6 phase types", 6, phases.size)
        phases.forEach { phase ->
            assertTrue("$phase should be GamePhase", phase is GamePhase)
        }
    }

    // ========== State Transition Scenarios ==========

    @Test
    fun `typical game flow progression`() {
        // Simulate a complete game flow
        var phase: GamePhase = GamePhase.NotStarted
        assertTrue("Should start as NotStarted", phase is GamePhase.NotStarted)

        // Load questions
        phase = GamePhase.Loaded
        assertTrue("Should transition to Loaded", phase is GamePhase.Loaded)

        // Start playing
        phase = GamePhase.Playing
        assertTrue("Should transition to Playing", phase is GamePhase.Playing)

        // Answer question
        phase = GamePhase.Answered("Paris", true, AnswerRevealState.PENDING)
        assertTrue("Should transition to Answered", phase is GamePhase.Answered)

        // Reveal answer
        phase = (phase as GamePhase.Answered).copy(revealState = AnswerRevealState.REVEALED)
        assertEquals("Reveal state should update", AnswerRevealState.REVEALED, phase.revealState)

        // Win game
        phase = GamePhase.Victory(1_000_000L)
        assertTrue("Should end with Victory", phase is GamePhase.Victory)
    }

    @Test
    fun `game over after wrong answer`() {
        // Start playing
        var phase: GamePhase = GamePhase.Playing

        // Wrong answer
        phase = GamePhase.Answered("Wrong", false, AnswerRevealState.REVEALED)
        assertFalse("Answer should be wrong", (phase as GamePhase.Answered).isCorrect)

        // Game over with guaranteed amount
        phase = GamePhase.GameOver(32000L)
        assertTrue("Should be GameOver", phase is GamePhase.GameOver)
        assertEquals("Should have guaranteed amount", 32000L, (phase as GamePhase.GameOver).finalAmount)
    }

    // ========== Hash Code Tests ==========

    @Test
    fun `data class phases have consistent hashCode`() {
        // Given
        val phase1 = GamePhase.Answered("A", true, AnswerRevealState.PENDING)
        val phase2 = GamePhase.Answered("A", true, AnswerRevealState.PENDING)

        // Then
        assertEquals("Equal phases should have same hashCode", phase1.hashCode(), phase2.hashCode())
    }

    @Test
    fun `GameOver hashCode is consistent`() {
        // Given
        val phase1 = GamePhase.GameOver(50000L)
        val phase2 = GamePhase.GameOver(50000L)

        // Then
        assertEquals("Equal GameOver should have same hashCode", phase1.hashCode(), phase2.hashCode())
    }

    @Test
    fun `Victory hashCode is consistent`() {
        // Given
        val phase1 = GamePhase.Victory(1000000L)
        val phase2 = GamePhase.Victory(1000000L)

        // Then
        assertEquals("Equal Victory should have same hashCode", phase1.hashCode(), phase2.hashCode())
    }

    @Test
    fun `object phases have stable hashCode`() {
        // Given
        val hash1 = GamePhase.NotStarted.hashCode()
        val hash2 = GamePhase.NotStarted.hashCode()

        // Then
        assertEquals("Same object should have consistent hash", hash1, hash2)
    }
}
