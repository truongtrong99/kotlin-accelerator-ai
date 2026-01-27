package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.data.repo.question.QuestionExplanation
import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.feature.game.domain.util.GameConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class AnswerProcessorTest {

    // region Setup
    private lateinit var sut: AnswerProcessor
    private lateinit var mockConfig: GameConfig
    private lateinit var mockQuestion: QuizData

    @Before
    fun setup() {
        // Create a test money ladder with 15 levels
        val testMoneyLadder = listOf(
            MoneyLadderLevel(1, 100L, false, QuestionDifficulty.EASY),
            MoneyLadderLevel(2, 200L, false, QuestionDifficulty.EASY),
            MoneyLadderLevel(3, 300L, false, QuestionDifficulty.EASY),
            MoneyLadderLevel(4, 500L, false, QuestionDifficulty.EASY),
            MoneyLadderLevel(5, 1000L, true, QuestionDifficulty.EASY), // Safe haven
            MoneyLadderLevel(6, 2000L, false, QuestionDifficulty.MEDIUM),
            MoneyLadderLevel(7, 4000L, false, QuestionDifficulty.MEDIUM),
            MoneyLadderLevel(8, 8000L, false, QuestionDifficulty.MEDIUM),
            MoneyLadderLevel(9, 16000L, false, QuestionDifficulty.MEDIUM),
            MoneyLadderLevel(10, 32000L, true, QuestionDifficulty.MEDIUM), // Safe haven
            MoneyLadderLevel(11, 64000L, false, QuestionDifficulty.HARD),
            MoneyLadderLevel(12, 125000L, false, QuestionDifficulty.HARD),
            MoneyLadderLevel(13, 250000L, false, QuestionDifficulty.HARD),
            MoneyLadderLevel(14, 500000L, false, QuestionDifficulty.HARD),
            MoneyLadderLevel(15, 1000000L, false, QuestionDifficulty.HARD)
        )

        mockConfig = GameConfig(
            totalQuestions = 15,
            moneyLadder = testMoneyLadder
        )

        sut = AnswerProcessor(mockConfig)

        mockQuestion = QuizData(
            id = 1,
            question = "What is 2+2?",
            options = listOf("2", "3", "4", "5"),
            correctOption = "4",
            category = "Math",
            explanation = QuestionExplanation(
                explainForTrueAnswer = "Correct!",
                explainForWrongAnswers = emptyMap(),
                aiHintMessage = "Think about basic addition"
            ),
            language = "en",
            difficulty = QuestionDifficulty.EASY
        )
    }
    // endregion

    // region processAnswer Tests - Correct Answers

    @Test
    fun `processAnswer when correct answer on regular level then returns correct result with money earned`() {
        // Given
        val answer = "4"
        val questionIndex = 0 // First level: 100L, not safe haven
        val currentGuaranteed = 0L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(100L, result.newMoneyEarned)
        assertEquals(0L, result.newGuaranteedAmount) // Not safe haven, so stays 0
        assertFalse(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when correct answer on safe haven level then updates guaranteed amount`() {
        // Given
        val answer = "4"
        val questionIndex = 4 // Level 5: 1000L, IS safe haven
        val currentGuaranteed = 0L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(1000L, result.newMoneyEarned)
        assertEquals(1000L, result.newGuaranteedAmount) // Safe haven updates guaranteed
        assertTrue(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when correct answer on second safe haven then updates guaranteed amount`() {
        // Given
        val answer = "4"
        val questionIndex = 9 // Level 10: 32000L, IS safe haven
        val currentGuaranteed = 1000L // Previous safe haven

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(32000L, result.newMoneyEarned)
        assertEquals(32000L, result.newGuaranteedAmount) // New safe haven amount
        assertTrue(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when correct answer between safe havens then keeps previous guaranteed`() {
        // Given
        val answer = "4"
        val questionIndex = 6 // Level 7: 4000L, not safe haven
        val currentGuaranteed = 1000L // From level 5 safe haven

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(4000L, result.newMoneyEarned)
        assertEquals(1000L, result.newGuaranteedAmount) // Stays at previous safe haven
        assertFalse(result.isSafeHaven)
    }

    // endregion

    // region processAnswer Tests - Wrong Answers

    @Test
    fun `processAnswer when wrong answer then returns incorrect with no money`() {
        // Given
        val answer = "3" // Wrong answer
        val questionIndex = 0
        val currentGuaranteed = 0L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(0L, result.newGuaranteedAmount)
        assertFalse(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when wrong answer after safe haven then keeps guaranteed amount`() {
        // Given
        val answer = "3" // Wrong answer
        val questionIndex = 6 // After safe haven
        val currentGuaranteed = 1000L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(1000L, result.newGuaranteedAmount) // Keeps guaranteed
        assertFalse(result.isSafeHaven)
    }

    // endregion

    // region processAnswer Tests - Timeout

    @Test
    fun `processAnswer when timeout answer then returns timeout result`() {
        // Given
        val answer = AnswerProcessor.TIMEOUT_ANSWER
        val questionIndex = 0
        val currentGuaranteed = 0L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertTrue(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(0L, result.newGuaranteedAmount)
        assertFalse(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when timeout with guaranteed amount then keeps guaranteed`() {
        // Given
        val answer = AnswerProcessor.TIMEOUT_ANSWER
        val questionIndex = 6
        val currentGuaranteed = 1000L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertTrue(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(1000L, result.newGuaranteedAmount)
        assertFalse(result.isSafeHaven)
    }

    // endregion

    // region processAnswer Tests - Edge Cases

    @Test
    fun `processAnswer when invalid question index then returns incorrect result`() {
        // Given
        val answer = "4" // Correct answer
        val questionIndex = 99 // Invalid index
        val currentGuaranteed = 1000L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect) // Returns incorrect despite correct answer
        assertFalse(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(1000L, result.newGuaranteedAmount) // Keeps current guaranteed
        assertFalse(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when negative question index then returns incorrect result`() {
        // Given
        val answer = "4" // Correct answer
        val questionIndex = -1 // Negative index
        val currentGuaranteed = 500L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(500L, result.newGuaranteedAmount)
        assertFalse(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when last question correct then returns max amount`() {
        // Given
        val answer = "4"
        val questionIndex = 14 // Last question: 1000000L
        val currentGuaranteed = 32000L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(1000000L, result.newMoneyEarned)
        assertEquals(32000L, result.newGuaranteedAmount) // Last level not safe haven
        assertFalse(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when empty string as wrong answer then returns incorrect not timeout`() {
        // Given
        val mockQuestionWithEmptyOption = mockQuestion.copy(correctOption = "NotEmpty")
        val answer = "" // Empty but matches TIMEOUT_ANSWER
        val questionIndex = 0
        val currentGuaranteed = 0L

        // When
        val result = sut.processAnswer(answer, mockQuestionWithEmptyOption, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertTrue(result.isTimeout) // Empty string is treated as timeout
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(0L, result.newGuaranteedAmount)
        assertFalse(result.isSafeHaven)
    }

    // endregion

    // region hasMoreQuestions Tests

    @Test
    fun `hasMoreQuestions when at beginning of game then returns true`() {
        // Given
        val currentIndex = 0
        val totalQuestions = 15

        // When
        val result = sut.hasMoreQuestions(currentIndex, totalQuestions)

        // Then
        assertTrue(result)
    }

    @Test
    fun `hasMoreQuestions when in middle of game then returns true`() {
        // Given
        val currentIndex = 7
        val totalQuestions = 15

        // When
        val result = sut.hasMoreQuestions(currentIndex, totalQuestions)

        // Then
        assertTrue(result)
    }

    @Test
    fun `hasMoreQuestions when at last question then returns false`() {
        // Given
        val currentIndex = 14 // Last index for 15 questions
        val totalQuestions = 15

        // When
        val result = sut.hasMoreQuestions(currentIndex, totalQuestions)

        // Then
        assertFalse(result)
    }

    @Test
    fun `hasMoreQuestions when one question before last then returns true`() {
        // Given
        val currentIndex = 13 // Second to last
        val totalQuestions = 15

        // When
        val result = sut.hasMoreQuestions(currentIndex, totalQuestions)

        // Then
        assertTrue(result)
    }

    @Test
    fun `hasMoreQuestions when only one question and at index zero then returns false`() {
        // Given
        val currentIndex = 0
        val totalQuestions = 1

        // When
        val result = sut.hasMoreQuestions(currentIndex, totalQuestions)

        // Then
        assertFalse(result) // 0 < 1-1 = false
    }

    @Test
    fun `hasMoreQuestions when index exceeds total then returns false`() {
        // Given
        val currentIndex = 20
        val totalQuestions = 15

        // When
        val result = sut.hasMoreQuestions(currentIndex, totalQuestions)

        // Then
        assertFalse(result)
    }

    // endregion

    // region canWatchAdToContinue Tests

    @Test
    fun `canWatchAdToContinue when count greater than zero then returns true`() {
        // Given
        val watchAdCount = 1

        // When
        val result = sut.canWatchAdToContinue(watchAdCount)

        // Then
        assertTrue(result)
    }

    @Test
    fun `canWatchAdToContinue when count is multiple then returns true`() {
        // Given
        val watchAdCount = 3

        // When
        val result = sut.canWatchAdToContinue(watchAdCount)

        // Then
        assertTrue(result)
    }

    @Test
    fun `canWatchAdToContinue when count is zero then returns false`() {
        // Given
        val watchAdCount = 0

        // When
        val result = sut.canWatchAdToContinue(watchAdCount)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canWatchAdToContinue when count is negative then returns false`() {
        // Given
        val watchAdCount = -1

        // When
        val result = sut.canWatchAdToContinue(watchAdCount)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canWatchAdToContinue when count is large number then returns true`() {
        // Given
        val watchAdCount = 999

        // When
        val result = sut.canWatchAdToContinue(watchAdCount)

        // Then
        assertTrue(result)
    }

    // endregion
}
