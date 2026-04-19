package com.creative.aiquiz.feature.game.domain.lifeline

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.data.repo.question.QuestionExplanation
import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.data.service.ai.AIHintResponse
import com.creative.aiquiz.data.service.ai.AIHintService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class DefaultLifelineHelperTest {

    // region Setup
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var mockDispatchers: QzDispatchers
    private lateinit var mockAIHintService: AIHintService
    private lateinit var sut: DefaultLifelineHelper

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        mockDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
            override val mainImmediate: CoroutineDispatcher = testDispatcher
        }

        mockAIHintService = mockk()
        // Default: AI service returns success with a generic hint and confidence
        coEvery {
            mockAIHintService.generateHint(any())
        } returns Result.success(AIHintResponse(hint = "Think about the context of this question.", confidence = 80))

        sut = DefaultLifelineHelper(mockDispatchers, mockAIHintService)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    // endregion

    // region Helper Functions
    private fun createMockQuestion(
        correctOption: String = "A",
        options: List<String> = listOf("A", "B", "C", "D"),
        difficulty: QuestionDifficulty = QuestionDifficulty.EASY
    ): QuizData {
        return QuizData(
            id = 1,
            question = "Test question?",
            options = options,
            correctOption = correctOption,
            category = "Test",
            explanation = QuestionExplanation(
                explainForTrueAnswer = "Correct explanation",
                explainForWrongAnswers = emptyMap(),
                aiHintMessage = "Think carefully about this"
            ),
            language = "en",
            difficulty = difficulty
        )
    }
    // endregion

    // region applyFiftyFifty Tests
    @Test
    fun `applyFiftyFifty when called then preserves correct answer`() = runTest {
        // Given
        val question = createMockQuestion(correctOption = "B")

        // When
        val result = sut.applyFiftyFifty(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertTrue("Correct answer must be preserved", result.contains("B"))
        assertTrue("Result must contain correct answer as non-empty", result.any { it == "B" })
    }

    @Test
    fun `applyFiftyFifty when called then returns exactly two non-empty options`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.applyFiftyFifty(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val nonEmptyOptions = result.filter { it.isNotEmpty() }
        assertEquals("Must have exactly 2 non-empty options", 2, nonEmptyOptions.size)
    }

    @Test
    fun `applyFiftyFifty when called then returns exactly two empty strings for removed options`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.applyFiftyFifty(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val emptyOptions = result.filter { it.isEmpty() }
        assertEquals("Must have exactly 2 empty options", 2, emptyOptions.size)
    }

    @Test
    fun `applyFiftyFifty when called then maintains original list size`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.applyFiftyFifty(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("Result size must match original options size", 4, result.size)
    }

    @Test
    fun `applyFiftyFifty when called then keeps one random wrong answer`() = runTest {
        // Given
        val question = createMockQuestion(correctOption = "A")

        // When
        val result = sut.applyFiftyFifty(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val nonEmptyOptions = result.filter { it.isNotEmpty() }
        assertTrue("Must contain correct answer A", nonEmptyOptions.contains("A"))
        val wrongAnswerKept = nonEmptyOptions.find { it != "A" }
        assertTrue("Must keep one wrong answer from B, C, D", wrongAnswerKept in listOf("B", "C", "D"))
    }

    @Test
    fun `applyFiftyFifty when question has only one wrong answer then keeps correct and that wrong answer`() = runTest {
        // Given
        val question = createMockQuestion(
            correctOption = "A",
            options = listOf("A", "B")
        )

        // When
        val result = sut.applyFiftyFifty(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("Must have 2 items", 2, result.size)
        assertEquals("First option must be A", "A", result[0])
        assertEquals("Second option must be B", "B", result[1])
    }

    @Test(expected = IllegalArgumentException::class)
    fun `applyFiftyFifty when question has no wrong answers then throws exception`() = runTest {
        // Given
        val question = createMockQuestion(
            correctOption = "A",
            options = listOf("A")
        )

        // When
        sut.applyFiftyFifty(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - expect exception
    }

    @Test
    fun `applyFiftyFifty when called multiple times then may return different wrong answers`() = runTest {
        // Given
        val question = createMockQuestion(correctOption = "A")
        val results = mutableSetOf<String>()

        // When - call multiple times to check randomness
        repeat(10) {
            val result = sut.applyFiftyFifty(question)
            testDispatcher.scheduler.advanceUntilIdle()
            val wrongAnswer = result.filter { it.isNotEmpty() && it != "A" }.firstOrNull()
            wrongAnswer?.let { results.add(it) }
        }

        // Then - over 10 iterations, we should see more than 1 different wrong answer
        // (statistical test - may occasionally fail but unlikely)
        assertTrue("Random wrong answer should vary", results.size > 1)
    }
    // endregion

    // region generateAudiencePoll Tests
    @Test
    fun `generateAudiencePoll when EASY difficulty then correct answer percentage between 60-80 percent`() = runTest {
        // Given
        val question = createMockQuestion(difficulty = QuestionDifficulty.EASY, correctOption = "A")

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val correctPercentage = result["A"] ?: 0f
        assertTrue("EASY: correct answer should be >= 0.60", correctPercentage >= 0.60f)
        assertTrue("EASY: correct answer should be <= 0.80", correctPercentage <= 0.80f)
    }

    @Test
    fun `generateAudiencePoll when MEDIUM difficulty then correct answer percentage between 40-65 percent`() = runTest {
        // Given
        val question = createMockQuestion(difficulty = QuestionDifficulty.MEDIUM, correctOption = "B")

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val correctPercentage = result["B"] ?: 0f
        assertTrue("MEDIUM: correct answer should be >= 0.40", correctPercentage >= 0.40f)
        assertTrue("MEDIUM: correct answer should be <= 0.65", correctPercentage <= 0.65f)
    }

    @Test
    fun `generateAudiencePoll when HARD difficulty then correct answer percentage between 25-55 percent`() = runTest {
        // Given
        val question = createMockQuestion(difficulty = QuestionDifficulty.HARD, correctOption = "C")

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val correctPercentage = result["C"] ?: 0f
        assertTrue("HARD: correct answer should be >= 0.25", correctPercentage >= 0.25f)
        assertTrue("HARD: correct answer should be <= 0.55", correctPercentage <= 0.55f)
    }

    @Test
    fun `generateAudiencePoll when called then all percentages sum to approximately 1_0`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val totalPercentage = result.values.sum()
        assertTrue("Total percentage should be very close to 1.0", kotlin.math.abs(totalPercentage - 1.0f) < 0.0001f)
    }

    @Test
    fun `generateAudiencePoll when called then returns map with all options`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("Map should have entry for all options", 4, result.size)
        assertTrue("Map should contain option A", result.containsKey("A"))
        assertTrue("Map should contain option B", result.containsKey("B"))
        assertTrue("Map should contain option C", result.containsKey("C"))
        assertTrue("Map should contain option D", result.containsKey("D"))
    }

    @Test
    fun `generateAudiencePoll when called then all percentages are non-negative`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        result.values.forEach { percentage ->
            assertTrue("All percentages should be >= 0", percentage >= 0f)
        }
    }

    @Test
    fun `generateAudiencePoll when called then all percentages are at most 1_0`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        result.values.forEach { percentage ->
            assertTrue("All percentages should be <= 1.0", percentage <= 1.0f)
        }
    }

    @Test
    fun `generateAudiencePoll when no wrong answers then correct answer gets 100 percent`() = runTest {
        // Given
        val question = createMockQuestion(
            correctOption = "A",
            options = listOf("A")
        )

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("Map should have 1 entry", 1, result.size)
        val correctPercentage = result["A"] ?: 0f
        assertEquals("Correct answer should get 100%", 1.0f, correctPercentage, 0.0001f)
    }

    @Test
    fun `generateAudiencePoll when called multiple times then produces different distributions`() = runTest {
        // Given
        val question = createMockQuestion(difficulty = QuestionDifficulty.MEDIUM)
        val results = mutableListOf<Map<String, Float>>()

        // When - generate multiple times
        repeat(5) {
            val result = sut.generateAudiencePoll(question)
            testDispatcher.scheduler.advanceUntilIdle()
            results.add(result)
        }

        // Then - distributions should vary
        val firstResult = results[0]
        val hasDifferentDistribution = results.any { it["A"] != firstResult["A"] }
        assertTrue("Distributions should vary due to randomness", hasDifferentDistribution)
    }

    @Test
    fun `generateAudiencePoll when EASY difficulty then wrong answers sum to 20-40 percent`() = runTest {
        // Given
        val question = createMockQuestion(difficulty = QuestionDifficulty.EASY, correctOption = "A")

        // When
        val result = sut.generateAudiencePoll(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val wrongAnswersSum = (result["B"] ?: 0f) + (result["C"] ?: 0f) + (result["D"] ?: 0f)
        assertTrue("Wrong answers should sum to 20-40%", wrongAnswersSum >= 0.20f)
        assertTrue("Wrong answers should sum to 20-40%", wrongAnswersSum <= 0.40f)
    }
    // endregion

    // region generateAIAssistant Tests
    @Test
    fun `generateAIAssistant when called then returns correct answer`() = runTest {
        // Given
        val question = createMockQuestion(correctOption = "B")

        // When
        val result = sut.generateAIAssistant(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("AI should select correct answer", "B", result.selectedAnswer)
    }

    @Test
    fun `generateAIAssistant when Gemini succeeds then returns Gemini hint with provider confidence`() = runTest {
        // Given
        val geminiHint = "Think about the scientific method."
        val geminiConfidence = 92
        coEvery {
            mockAIHintService.generateHint(any())
        } returns Result.success(AIHintResponse(hint = geminiHint, confidence = geminiConfidence))

        val question = createMockQuestion(correctOption = "B")

        // When
        val result = sut.generateAIAssistant(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("B", result.selectedAnswer)
        assertEquals(geminiHint, result.hint)
        assertEquals(geminiConfidence, result.confidence)
        assertEquals(false, result.isLoading)
    }

    @Test
    fun `generateAIAssistant when Gemini fails then returns local fallback hint`() = runTest {
        // Given
        coEvery {
            mockAIHintService.generateHint(any())
        } returns Result.failure(Exception("API error"))

        val localHint = "This is a custom hint"
        val question = createMockQuestion().copy(
            explanation = QuestionExplanation(
                explainForTrueAnswer = "Correct!",
                explainForWrongAnswers = emptyMap(),
                aiHintMessage = localHint
            )
        )

        // When
        val result = sut.generateAIAssistant(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(localHint, result.hint)
        assertEquals(false, result.isLoading)
        assertEquals(null, result.errorMessage)
    }

    @Test
    fun `generateAIAssistant when Gemini succeeds then uses provider confidence`() = runTest {
        // Given
        val providerConfidence = 78
        coEvery {
            mockAIHintService.generateHint(any())
        } returns Result.success(AIHintResponse(hint = "hint", confidence = providerConfidence))
        val question = createMockQuestion()

        // When
        val result = sut.generateAIAssistant(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("Confidence should come from provider", providerConfidence, result.confidence)
    }

    @Test
    fun `generateAIAssistant when Gemini fails then uses default confidence 85`() = runTest {
        // Given
        coEvery {
            mockAIHintService.generateHint(any())
        } returns Result.failure(Exception("API error"))
        val question = createMockQuestion()

        // When
        val result = sut.generateAIAssistant(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("Fallback should use default confidence 85", 85, result.confidence)
    }

    @Test
    fun `generateAIAssistant when different questions then returns different correct answers`() = runTest {
        // Given
        val question1 = createMockQuestion(correctOption = "A")
        val question2 = createMockQuestion(correctOption = "D")

        // When
        val result1 = sut.generateAIAssistant(question1)
        testDispatcher.scheduler.advanceUntilIdle()
        val result2 = sut.generateAIAssistant(question2)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals("First AI should select A", "A", result1.selectedAnswer)
        assertEquals("Second AI should select D", "D", result2.selectedAnswer)
        assertNotEquals("AI answers should differ", result1.selectedAnswer, result2.selectedAnswer)
    }

    @Test
    fun `generateAIAssistant when called then returns all required fields`() = runTest {
        // Given
        val question = createMockQuestion()

        // When
        val result = sut.generateAIAssistant(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertTrue("selectedAnswer should not be empty", result.selectedAnswer.isNotEmpty())
        assertTrue("hint should not be empty", result.hint.isNotEmpty())
        assertTrue("confidence should be positive", result.confidence > 0)
    }

    @Test
    fun `generateAIAssistant when called then passes QuizData to service`() = runTest {
        // Given
        val question = createMockQuestion(
            correctOption = "C",
            options = listOf("A", "B", "C", "D")
        )

        var capturedQuizData: QuizData? = null

        coEvery {
            mockAIHintService.generateHint(any())
        } answers {
            capturedQuizData = firstArg()
            Result.success(AIHintResponse(hint = "Hint", confidence = 80))
        }

        // When
        sut.generateAIAssistant(question)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(question, capturedQuizData)
    }

}
