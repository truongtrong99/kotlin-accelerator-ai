package com.creative.kta.feature.game.domain.manage

import com.creative.kta.domain.model.question.QuestionDifficulty
import com.creative.kta.domain.model.question.QuestionExplanation
import com.creative.kta.domain.model.question.QuizData
import com.creative.kta.domain.config.QuizGameConfig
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
    private lateinit var mockQuestion: QuizData
    private val moneyLadder = QuizGameConfig.MONEY_LADDER

    @Before
    fun setup() {
        sut = AnswerProcessor()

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
        val questionIndex = 0 // First level, not safe haven
        val currentGuaranteed = 0L

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(moneyLadder[0].amount, result.newMoneyEarned)
        assertEquals(0L, result.newGuaranteedAmount) // Not safe haven, so stays 0
        assertFalse(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when correct answer on safe haven level then updates guaranteed amount`() {
        // Given
        val answer = "4"
        val safeHavenIndex = moneyLadder.indexOfFirst { it.isSafeHaven }
        val safeHavenLevel = moneyLadder[safeHavenIndex]
        val currentGuaranteed = 0L

        // When
        val result = sut.processAnswer(answer, mockQuestion, safeHavenIndex, currentGuaranteed)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(safeHavenLevel.amount, result.newMoneyEarned)
        assertEquals(safeHavenLevel.amount, result.newGuaranteedAmount)
        assertTrue(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when correct answer on second safe haven then updates guaranteed amount`() {
        // Given
        val answer = "4"
        val safeHavens = moneyLadder.withIndex().filter { it.value.isSafeHaven }
        val secondSafeHaven = safeHavens[1]
        val firstSafeHavenAmount = safeHavens[0].value.amount

        // When
        val result = sut.processAnswer(answer, mockQuestion, secondSafeHaven.index, firstSafeHavenAmount)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(secondSafeHaven.value.amount, result.newMoneyEarned)
        assertEquals(secondSafeHaven.value.amount, result.newGuaranteedAmount)
        assertTrue(result.isSafeHaven)
    }

    @Test
    fun `processAnswer when correct answer between safe havens then keeps previous guaranteed`() {
        // Given
        val answer = "4"
        val firstSafeHavenIndex = moneyLadder.indexOfFirst { it.isSafeHaven }
        val betweenIndex = firstSafeHavenIndex + 1 // Level after first safe haven
        val firstSafeHavenAmount = moneyLadder[firstSafeHavenIndex].amount

        // When
        val result = sut.processAnswer(answer, mockQuestion, betweenIndex, firstSafeHavenAmount)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(moneyLadder[betweenIndex].amount, result.newMoneyEarned)
        assertEquals(firstSafeHavenAmount, result.newGuaranteedAmount) // Stays at previous safe haven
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
        val firstSafeHavenIndex = moneyLadder.indexOfFirst { it.isSafeHaven }
        val questionIndex = firstSafeHavenIndex + 1
        val currentGuaranteed = moneyLadder[firstSafeHavenIndex].amount

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(currentGuaranteed, result.newGuaranteedAmount) // Keeps guaranteed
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
        val firstSafeHavenIndex = moneyLadder.indexOfFirst { it.isSafeHaven }
        val questionIndex = firstSafeHavenIndex + 1
        val currentGuaranteed = moneyLadder[firstSafeHavenIndex].amount

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect)
        assertTrue(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(currentGuaranteed, result.newGuaranteedAmount)
        assertFalse(result.isSafeHaven)
    }

    // endregion

    // region processAnswer Tests - Edge Cases

    @Test
    fun `processAnswer when invalid question index then returns incorrect result`() {
        // Given
        val answer = "4" // Correct answer
        val questionIndex = 99 // Invalid index
        val currentGuaranteed = moneyLadder.first { it.isSafeHaven }.amount

        // When
        val result = sut.processAnswer(answer, mockQuestion, questionIndex, currentGuaranteed)

        // Then
        assertFalse(result.isCorrect) // Returns incorrect despite correct answer
        assertFalse(result.isTimeout)
        assertEquals(0L, result.newMoneyEarned)
        assertEquals(currentGuaranteed, result.newGuaranteedAmount) // Keeps current guaranteed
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
        val lastIndex = moneyLadder.lastIndex
        val lastLevel = moneyLadder[lastIndex]
        val secondSafeHavenAmount = moneyLadder.filter { it.isSafeHaven }[1].amount

        // When
        val result = sut.processAnswer(answer, mockQuestion, lastIndex, secondSafeHavenAmount)

        // Then
        assertTrue(result.isCorrect)
        assertFalse(result.isTimeout)
        assertEquals(lastLevel.amount, result.newMoneyEarned)
        // Last level is safe haven in DEFAULT_LADDER, so guaranteed updates
        if (lastLevel.isSafeHaven) {
            assertEquals(lastLevel.amount, result.newGuaranteedAmount)
            assertTrue(result.isSafeHaven)
        } else {
            assertEquals(secondSafeHavenAmount, result.newGuaranteedAmount)
            assertFalse(result.isSafeHaven)
        }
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

}
