package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuestionExplanation
import com.creative.aiquiz.biz.repo.question.QuizData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [AnswerProcessor].
 */
class AnswerProcessorTest {

    private lateinit var processor: AnswerProcessor

    private fun createQuestion(correctOption: String = "A") = QuizData(
        id = 1,
        question = "Test question?",
        options = listOf("A", "B", "C", "D"),
        correctOption = correctOption,
        category = "Test",
        explanation = QuestionExplanation("", emptyMap(), ""),
        language = "en",
        difficulty = QuestionDifficulty.EASY
    )

    @Before
    fun setup() {
        processor = AnswerProcessor()
    }

    // ========== processAnswer Tests ==========

    @Test
    fun `processAnswer correct answer returns isCorrect true`() {
        val result = processor.processAnswer(
            answer = "A",
            question = createQuestion(correctOption = "A"),
            questionIndex = 0,
            currentGuaranteed = 0L
        )
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
    }

    @Test
    fun `processAnswer wrong answer returns isCorrect false`() {
        val result = processor.processAnswer(
            answer = "B",
            question = createQuestion(correctOption = "A"),
            questionIndex = 0,
            currentGuaranteed = 0L
        )
        assertFalse(result.isCorrect)
        assertFalse(result.isTimeout)
    }

    @Test
    fun `processAnswer timeout returns isTimeout true`() {
        val result = processor.processAnswer(
            answer = AnswerProcessor.TIMEOUT_ANSWER,
            question = createQuestion(),
            questionIndex = 0,
            currentGuaranteed = 0L
        )
        assertFalse(result.isCorrect)
        assertTrue(result.isTimeout)
    }

    @Test
    fun `processAnswer correct updates money earned`() {
        val result = processor.processAnswer(
            answer = "A",
            question = createQuestion(correctOption = "A"),
            questionIndex = 0, // Level 1 = 1000
            currentGuaranteed = 0L
        )
        assertTrue(result.isCorrect)
        assertEquals(1_000L, result.newMoneyEarned)
    }

    @Test
    fun `processAnswer wrong returns zero money earned`() {
        val result = processor.processAnswer(
            answer = "B",
            question = createQuestion(correctOption = "A"),
            questionIndex = 0,
            currentGuaranteed = 0L
        )
        assertEquals(0L, result.newMoneyEarned)
    }

    @Test
    fun `processAnswer correct at safe haven updates guaranteed`() {
        // Question 5 (index 4) is safe haven with 20K
        val result = processor.processAnswer(
            answer = "A",
            question = createQuestion(correctOption = "A"),
            questionIndex = 4,
            currentGuaranteed = 0L
        )
        assertTrue(result.isCorrect)
        assertTrue(result.isSafeHaven)
        assertEquals(20_000L, result.newGuaranteedAmount)
        assertEquals(20_000L, result.newMoneyEarned)
    }

    @Test
    fun `processAnswer correct at non-safe haven keeps guaranteed`() {
        // Question 3 (index 2) is NOT a safe haven
        val result = processor.processAnswer(
            answer = "A",
            question = createQuestion(correctOption = "A"),
            questionIndex = 2,
            currentGuaranteed = 0L
        )
        assertTrue(result.isCorrect)
        assertFalse(result.isSafeHaven)
        assertEquals(0L, result.newGuaranteedAmount)
    }

    @Test
    fun `processAnswer correct at second safe haven updates guaranteed`() {
        // Question 10 (index 9) is second safe haven with 400K
        val result = processor.processAnswer(
            answer = "A",
            question = createQuestion(correctOption = "A"),
            questionIndex = 9,
            currentGuaranteed = 20_000L
        )
        assertTrue(result.isCorrect)
        assertTrue(result.isSafeHaven)
        assertEquals(400_000L, result.newGuaranteedAmount)
    }

    @Test
    fun `processAnswer invalid index returns incorrect`() {
        val result = processor.processAnswer(
            answer = "A",
            question = createQuestion(correctOption = "A"),
            questionIndex = 100, // Invalid
            currentGuaranteed = 0L
        )
        assertFalse(result.isCorrect)
        assertEquals(0L, result.newMoneyEarned)
    }

    // ========== hasMoreQuestions Tests ==========

    @Test
    fun `hasMoreQuestions returns true when not at last question`() {
        assertTrue(processor.hasMoreQuestions(currentIndex = 0, totalQuestions = 15))
        assertTrue(processor.hasMoreQuestions(currentIndex = 13, totalQuestions = 15))
    }

    @Test
    fun `hasMoreQuestions returns false at last question`() {
        assertFalse(processor.hasMoreQuestions(currentIndex = 14, totalQuestions = 15))
    }

    // ========== canWatchAdToContinue Tests ==========

    @Test
    fun `canWatchAdToContinue returns true when count greater than zero`() {
        assertTrue(processor.canWatchAdToContinue(watchAdCount = 1))
        assertTrue(processor.canWatchAdToContinue(watchAdCount = 5))
    }

    @Test
    fun `canWatchAdToContinue returns false when count is zero`() {
        assertFalse(processor.canWatchAdToContinue(watchAdCount = 0))
    }
}
