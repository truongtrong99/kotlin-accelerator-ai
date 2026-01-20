package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.lifeline.LifelineState
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuestionExplanation
import com.creative.aiquiz.biz.repo.question.QuizData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [SessionData].
 */
class SessionDataTest {

    private fun createQuestion(id: Int = 1) = QuizData(
        id = id,
        question = "Question $id?",
        options = listOf("A", "B", "C", "D"),
        correctOption = "A",
        category = "Test",
        explanation = QuestionExplanation("", emptyMap(), ""),
        language = "en",
        difficulty = QuestionDifficulty.EASY
    )

    private fun createSessionWithQuestions(count: Int = 3) = SessionData(
        sessionId = "test-session-id",
        questions = (1..count).map { createQuestion(it) },
        currentQuestionIndex = 0,
        availableLifelines = listOf(
            LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true),
            LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true)
        ),
        moneyEarned = 0L,
        guaranteedAmount = 0L,
        watchAdCount = 1
    )

    // ========== empty Tests ==========

    @Test
    fun `empty creates uninitialized session`() {
        val session = SessionData.empty()
        assertFalse(session.isInitialized())
        assertTrue(session.questions.isEmpty())
        assertEquals(0, session.currentQuestionIndex)
    }

    // ========== isInitialized Tests ==========

    @Test
    fun `isInitialized returns true when questions exist`() {
        val session = createSessionWithQuestions()
        assertTrue(session.isInitialized())
    }

    @Test
    fun `isInitialized returns false when no questions`() {
        val session = SessionData.empty()
        assertFalse(session.isInitialized())
    }

    // ========== currentQuestion Tests ==========

    @Test
    fun `currentQuestion returns question at current index`() {
        val session = createSessionWithQuestions()
        assertEquals(1, session.currentQuestion.id)
    }

    @Test
    fun `currentQuestion returns correct question after index update`() {
        val session = createSessionWithQuestions().copy(currentQuestionIndex = 2)
        assertEquals(3, session.currentQuestion.id)
    }

    // ========== canUseLifeline Tests ==========

    @Test
    fun `canUseLifeline returns true for available lifeline`() {
        val session = createSessionWithQuestions()
        assertTrue(session.canUseLifeline(LifelineType.FIFTY_FIFTY))
    }

    @Test
    fun `canUseLifeline returns false for used lifeline`() {
        val session = createSessionWithQuestions().copy(
            availableLifelines = listOf(
                LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = true, isAvailable = true)
            )
        )
        assertFalse(session.canUseLifeline(LifelineType.FIFTY_FIFTY))
    }

    @Test
    fun `canUseLifeline returns false for non-existent lifeline`() {
        val session = createSessionWithQuestions()
        assertFalse(session.canUseLifeline(LifelineType.AI_ASSISTANT))
    }

    // ========== withLifelineUsed Tests ==========

    @Test
    fun `withLifelineUsed marks specific lifeline as used`() {
        val session = createSessionWithQuestions()
        val updated = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        assertFalse(updated.canUseLifeline(LifelineType.FIFTY_FIFTY))
        assertTrue(updated.canUseLifeline(LifelineType.AUDIENCE_POLL))
    }

    @Test
    fun `withLifelineUsed preserves other data`() {
        val session = createSessionWithQuestions().copy(moneyEarned = 10_000L)
        val updated = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        assertEquals(10_000L, updated.moneyEarned)
        assertEquals(3, updated.questions.size)
    }

    // ========== Data Integrity Tests ==========

    @Test
    fun `copy preserves all fields`() {
        val session = SessionData(
            sessionId = "test-session-id",
            questions = listOf(createQuestion()),
            currentQuestionIndex = 1,
            availableLifelines = listOf(
                LifelineState(LifelineType.FIFTY_FIFTY, true, true)
            ),
            moneyEarned = 50_000L,
            guaranteedAmount = 20_000L,
            watchAdCount = 2
        )

        val copy = session.copy(moneyEarned = 100_000L)

        assertEquals(100_000L, copy.moneyEarned)
        assertEquals(20_000L, copy.guaranteedAmount)
        assertEquals(1, copy.currentQuestionIndex)
        assertEquals(2, copy.watchAdCount)
    }
}
