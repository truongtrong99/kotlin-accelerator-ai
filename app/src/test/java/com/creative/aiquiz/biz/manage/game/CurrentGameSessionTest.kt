package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.lifeline.LifelineState
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.util.MockDataFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for CurrentGameSession domain logic.
 * Tests session state management, question navigation, and lifeline tracking.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class CurrentGameSessionTest {

    // ========== Empty Session Tests ==========

    @Test
    fun `empty returns session with default values`() {
        // When
        val session = CurrentGameSession.empty()

        // Then
        assertEquals("Session ID should be empty", "", session.sessionId)
        assertTrue("Questions should be empty", session.questions.isEmpty())
        assertEquals("Current index should be 0", 0, session.currentQuestionIndex)
        assertTrue("Lifelines should be empty", session.availableLifelines.isEmpty())
        assertEquals("Money earned should be 0", 0L, session.moneyEarned)
        assertEquals("Guaranteed amount should be 0", 0L, session.guaranteedAmount)
        assertEquals("Game phase should be NotStarted", GamePhase.NotStarted, session.gamePhase)
        assertEquals("UI overlay should be None", UIOverlay.None, session.uiOverlay)
        assertEquals("Watch ad count should be 0", 0, session.watchAdCount)
    }

    @Test
    fun `empty creates multiple unique instances`() {
        // When
        val session1 = CurrentGameSession.empty()
        val session2 = CurrentGameSession.empty()

        // Then - both are equal because session ID is empty string
        assertEquals("Empty sessions should be equal", session1, session2)
    }

    // ========== isInitialized Tests ==========

    @Test
    fun `isInitialized returns false for empty session`() {
        // Given
        val session = CurrentGameSession.empty()

        // Then
        assertFalse("Empty session should not be initialized", session.isInitialized())
    }

    @Test
    fun `isInitialized returns true when questions present`() {
        // Given
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData())
        )

        // Then
        assertTrue("Session with questions should be initialized", session.isInitialized())
    }

    @Test
    fun `isInitialized returns true for multiple questions`() {
        // Given
        val questions = (1..15).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(questions = questions)

        // Then
        assertTrue("Session with 15 questions should be initialized", session.isInitialized())
    }

    // ========== currentQuestion Tests ==========

    @Test
    fun `currentQuestion returns question at current index`() {
        // Given
        val questions = (1..5).map { MockDataFactory.createQuizData(id = it, question = "Q$it") }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 2
        )

        // When
        val current = session.currentQuestion

        // Then
        assertEquals("Should return question at index 2", "Q3", current.question)
        assertEquals("ID should be 3", 3, current.id)
    }

    @Test
    fun `currentQuestion returns first question when index is 0`() {
        // Given
        val questions = (1..5).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 0
        )

        // When
        val current = session.currentQuestion

        // Then
        assertEquals("Should return first question", 1, current.id)
    }

    @Test
    fun `currentQuestion returns last question when index is last`() {
        // Given
        val questions = (1..5).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 4
        )

        // When
        val current = session.currentQuestion

        // Then
        assertEquals("Should return last question", 5, current.id)
    }

    // ========== hasMoreQuestions Tests ==========

    @Test
    fun `hasMoreQuestions returns true when not at last question`() {
        // Given
        val questions = (1..15).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 5
        )

        // Then
        assertTrue("Should have more questions at index 5 of 15", session.hasMoreQuestions())
    }

    @Test
    fun `hasMoreQuestions returns false at last question`() {
        // Given
        val questions = (1..15).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 14
        )

        // Then
        assertFalse("Should not have more questions at last index", session.hasMoreQuestions())
    }

    @Test
    fun `hasMoreQuestions returns false for single question`() {
        // Given
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            currentQuestionIndex = 0
        )

        // Then
        assertFalse("Single question session should have no more", session.hasMoreQuestions())
    }

    // ========== canUseLifeline Tests ==========

    @Test
    fun `canUseLifeline returns true for available unused lifeline during Playing`() {
        // Given
        val lifelines = listOf(
            LifelineState(LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true)
        )
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines,
            gamePhase = GamePhase.Playing
        )

        // Then
        assertTrue("Should be able to use FIFTY_FIFTY", session.canUseLifeline(LifelineType.FIFTY_FIFTY))
    }

    @Test
    fun `canUseLifeline returns false for used lifeline`() {
        // Given
        val lifelines = listOf(
            LifelineState(LifelineType.FIFTY_FIFTY, isUsed = true, isAvailable = true)
        )
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines,
            gamePhase = GamePhase.Playing
        )

        // Then
        assertFalse("Should not use already used lifeline", session.canUseLifeline(LifelineType.FIFTY_FIFTY))
    }

    @Test
    fun `canUseLifeline returns false for unavailable lifeline`() {
        // Given
        val lifelines = listOf(
            LifelineState(LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = false)
        )
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines,
            gamePhase = GamePhase.Playing
        )

        // Then
        assertFalse("Should not use unavailable lifeline", session.canUseLifeline(LifelineType.FIFTY_FIFTY))
    }

    @Test
    fun `canUseLifeline returns false when not in Playing phase`() {
        // Given
        val lifelines = listOf(
            LifelineState(LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true)
        )
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines,
            gamePhase = GamePhase.NotStarted
        )

        // Then
        assertFalse("Should not use lifeline outside Playing phase", session.canUseLifeline(LifelineType.FIFTY_FIFTY))
    }

    @Test
    fun `canUseLifeline returns false for nonexistent lifeline type`() {
        // Given
        val lifelines = listOf(
            LifelineState(LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true)
        )
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines,
            gamePhase = GamePhase.Playing
        )

        // Then
        assertFalse("Should not use lifeline not in list", session.canUseLifeline(LifelineType.AI_ASSISTANT))
    }

    // ========== withLifelineUsed Tests ==========

    @Test
    fun `withLifelineUsed marks lifeline as used`() {
        // Given
        val lifelines = listOf(
            LifelineState(LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true),
            LifelineState(LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true)
        )
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines
        )

        // When
        val updated = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        // Then
        val fiftyFifty = updated.availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }
        val audiencePoll = updated.availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }

        assertTrue("FIFTY_FIFTY should be marked as used", fiftyFifty!!.isUsed)
        assertFalse("AUDIENCE_POLL should remain unused", audiencePoll!!.isUsed)
    }

    @Test
    fun `withLifelineUsed returns new session instance`() {
        // Given
        val lifelines = listOf(
            LifelineState(LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true)
        )
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines
        )

        // When
        val updated = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        // Then
        assertNotEquals("Should return different instance", session, updated)
        assertFalse("Original should remain unchanged", session.availableLifelines[0].isUsed)
    }

    // ========== withNextQuestion Tests ==========

    @Test
    fun `withNextQuestion increments index and sets Playing phase`() {
        // Given
        val questions = (1..15).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 5,
            gamePhase = GamePhase.Loaded
        )

        // When
        val next = session.withNextQuestion()

        // Then
        assertEquals("Index should increment", 6, next.currentQuestionIndex)
        assertEquals("Phase should be Playing", GamePhase.Playing, next.gamePhase)
        assertEquals("Overlay should be None", UIOverlay.None, next.uiOverlay)
    }

    @Test
    fun `withNextQuestion throws when no more questions`() {
        // Given
        val questions = (1..5).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 4 // Last question
        )

        // Then
        assertThrows(IllegalArgumentException::class.java) {
            session.withNextQuestion()
        }
    }

    @Test
    fun `withNextQuestion resets overlay to None`() {
        // Given
        val questions = (1..15).map { MockDataFactory.createQuizData(id = it) }
        val session = CurrentGameSession.empty().copy(
            questions = questions,
            currentQuestionIndex = 0,
            uiOverlay = UIOverlay.MoneyLadder
        )

        // When
        val next = session.withNextQuestion()

        // Then
        assertEquals("Overlay should reset to None", UIOverlay.None, next.uiOverlay)
    }

    // ========== canWalkAway Tests ==========

    @Test
    fun `canWalkAway returns true when initialized and has guaranteed amount`() {
        // Given
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            guaranteedAmount = 1000L
        )

        // Then
        assertTrue("Should be able to walk away with money", session.canWalkAway())
    }

    @Test
    fun `canWalkAway returns false when not initialized`() {
        // Given
        val session = CurrentGameSession.empty().copy(
            guaranteedAmount = 1000L
        )

        // Then
        assertFalse("Cannot walk away without questions", session.canWalkAway())
    }

    @Test
    fun `canWalkAway returns false when guaranteed amount is zero`() {
        // Given
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            guaranteedAmount = 0L
        )

        // Then
        assertFalse("Cannot walk away with zero guaranteed", session.canWalkAway())
    }

    // ========== Data Class Behavior Tests ==========

    @Test
    fun `copy preserves unmodified fields`() {
        // Given
        val original = CurrentGameSession.empty().copy(
            sessionId = "session_123",
            questions = listOf(MockDataFactory.createQuizData()),
            moneyEarned = 5000L,
            guaranteedAmount = 1000L
        )

        // When
        val copied = original.copy(moneyEarned = 10000L)

        // Then
        assertEquals("Session ID preserved", "session_123", copied.sessionId)
        assertEquals("Questions preserved", original.questions, copied.questions)
        assertEquals("Money earned updated", 10000L, copied.moneyEarned)
        assertEquals("Guaranteed preserved", 1000L, copied.guaranteedAmount)
    }

    @Test
    fun `equals compares all fields`() {
        // Given
        val questions = listOf(MockDataFactory.createQuizData())
        val session1 = CurrentGameSession.empty().copy(
            sessionId = "same",
            questions = questions
        )
        val session2 = CurrentGameSession.empty().copy(
            sessionId = "same",
            questions = questions
        )
        val session3 = CurrentGameSession.empty().copy(
            sessionId = "different",
            questions = questions
        )

        // Then
        assertEquals("Same values should be equal", session1, session2)
        assertNotEquals("Different session ID should not be equal", session1, session3)
    }

    @Test
    fun `hashCode is consistent with equals`() {
        // Given
        val questions = listOf(MockDataFactory.createQuizData())
        val session1 = CurrentGameSession.empty().copy(
            sessionId = "same",
            questions = questions
        )
        val session2 = CurrentGameSession.empty().copy(
            sessionId = "same",
            questions = questions
        )

        // Then
        assertEquals("Equal objects should have same hashCode", session1.hashCode(), session2.hashCode())
    }

    // ========== Integration Scenarios ==========

    @Test
    fun `full game session flow`() {
        // Given - Start with empty session
        val session = CurrentGameSession.empty()
        assertFalse("Should not be initialized", session.isInitialized())

        // Initialize with questions
        val questions = (1..15).map { MockDataFactory.createQuizData(id = it) }
        val lifelines = LifelineType.entries.map {
            LifelineState(it, isUsed = false, isAvailable = true)
        }

        val initialized = session.copy(
            sessionId = "game_001",
            questions = questions,
            availableLifelines = lifelines,
            gamePhase = GamePhase.Playing
        )
        assertTrue("Should be initialized", initialized.isInitialized())
        assertEquals("Should start at first question", 0, initialized.currentQuestionIndex)

        // Use a lifeline
        val afterLifeline = initialized.withLifelineUsed(LifelineType.FIFTY_FIFTY)
        assertFalse("FIFTY_FIFTY should not be usable", afterLifeline.canUseLifeline(LifelineType.FIFTY_FIFTY))
        assertTrue("AUDIENCE_POLL should still be usable", afterLifeline.canUseLifeline(LifelineType.AUDIENCE_POLL))

        // Move to next question
        val nextQuestion = afterLifeline.withNextQuestion()
        assertEquals("Should be at question 2", 1, nextQuestion.currentQuestionIndex)
        assertTrue("Should have more questions", nextQuestion.hasMoreQuestions())
    }

    @Test
    fun `session with all lifelines used`() {
        // Given
        val lifelines = LifelineType.entries.map {
            LifelineState(it, isUsed = true, isAvailable = true)
        }
        val session = CurrentGameSession.empty().copy(
            questions = listOf(MockDataFactory.createQuizData()),
            availableLifelines = lifelines,
            gamePhase = GamePhase.Playing
        )

        // Then - No lifeline should be usable
        LifelineType.entries.forEach { type ->
            assertFalse("$type should not be usable", session.canUseLifeline(type))
        }
    }
}
