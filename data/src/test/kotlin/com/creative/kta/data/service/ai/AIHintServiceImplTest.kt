package com.creative.kta.data.service.ai

import com.creative.kta.domain.model.question.QuestionDifficulty
import com.creative.kta.domain.model.question.QuestionExplanation
import com.creative.kta.domain.model.question.QuizData
import com.creative.kta.data.service.ai.provider.AIHintProvider
import com.creative.kta.data.service.config.GeminiConfig
import com.creative.kta.data.service.config.RemoteConfigManager
import com.creative.kta.domain.service.ai.AIHintResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AIHintServiceImplTest {

    private lateinit var mockRemoteConfig: RemoteConfigManager
    private lateinit var mockPrimaryProvider: AIHintProvider
    private lateinit var mockFallbackProvider: AIHintProvider

    private val testQuizData = QuizData(
        id = 1,
        question = "Test question?",
        options = listOf("A", "B", "C", "D"),
        correctOption = "A",
        category = "Test",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Correct",
            explainForWrongAnswers = emptyMap(),
            aiHintMessage = "Local hint"
        ),
        language = "en",
        difficulty = QuestionDifficulty.EASY
    )

    @Before
    fun setup() {
        mockRemoteConfig = mockk {
            coEvery { getGeminiConfig() } returns GeminiConfig()
        }
        mockPrimaryProvider = mockk()
        mockFallbackProvider = mockk()
    }

    private fun createSut() = AIHintServiceImpl(mockRemoteConfig, mockPrimaryProvider, mockFallbackProvider)

    @Test
    fun `generateHint when primary available and succeeds then returns hint`() = runTest {
        val expectedHint = "Primary hint"
        coEvery { mockPrimaryProvider.isAvailable() } returns true
        coEvery { mockPrimaryProvider.generateHint(any(), any()) } returns Result.success(
            AIHintResponse(hint = expectedHint)
        )

        val result = createSut().generateHint(testQuizData)

        assertTrue(result.isSuccess)
        assertEquals(expectedHint, result.getOrNull()?.hint)
        coVerify(exactly = 0) { mockFallbackProvider.generateHint(any(), any()) }
    }

    @Test
    fun `generateHint when primary unavailable then uses fallback`() = runTest {
        val fallbackHint = "Fallback hint"
        coEvery { mockPrimaryProvider.isAvailable() } returns false
        coEvery { mockFallbackProvider.generateHint(any(), any()) } returns Result.success(
            AIHintResponse(hint = fallbackHint)
        )

        val result = createSut().generateHint(testQuizData)

        assertTrue(result.isSuccess)
        assertEquals(fallbackHint, result.getOrNull()?.hint)
        coVerify(exactly = 0) { mockPrimaryProvider.generateHint(any(), any()) }
    }

    @Test
    fun `generateHint when primary fails then uses fallback`() = runTest {
        val fallbackHint = "Fallback hint"
        coEvery { mockPrimaryProvider.isAvailable() } returns true
        coEvery { mockPrimaryProvider.generateHint(any(), any()) } returns Result.failure(
            Exception("API error")
        )
        coEvery { mockFallbackProvider.generateHint(any(), any()) } returns Result.success(
            AIHintResponse(hint = fallbackHint)
        )

        val result = createSut().generateHint(testQuizData)

        assertTrue(result.isSuccess)
        assertEquals(fallbackHint, result.getOrNull()?.hint)
    }

    @Test
    fun `generateHint when invalid template then uses fallback provider`() = runTest {
        val fallbackHint = "Fallback hint"
        coEvery { mockRemoteConfig.getGeminiConfig() } returns GeminiConfig(hintPrompt = "no placeholders")
        coEvery { mockFallbackProvider.generateHint(any(), any()) } returns Result.success(
            AIHintResponse(hint = fallbackHint)
        )

        val result = createSut().generateHint(testQuizData)

        assertTrue(result.isSuccess)
        assertEquals(fallbackHint, result.getOrNull()?.hint)
        coVerify(exactly = 0) { mockPrimaryProvider.isAvailable() }
    }

    @Test
    fun `generateHint when primary succeeds then preserves confidence from provider`() = runTest {
        val expectedConfidence = 92
        coEvery { mockPrimaryProvider.isAvailable() } returns true
        coEvery { mockPrimaryProvider.generateHint(any(), any()) } returns Result.success(
            AIHintResponse(hint = "hint", confidence = expectedConfidence)
        )

        val result = createSut().generateHint(testQuizData)

        assertTrue(result.isSuccess)
        assertEquals(expectedConfidence, result.getOrNull()?.confidence)
    }

    // region hasValidTemplate Tests
    @Test
    fun `hasValidTemplate when both placeholders present then returns true`() {
        assertTrue(createSut().hasValidTemplate("What is {question}? Options: {options}"))
    }

    @Test
    fun `hasValidTemplate when question placeholder missing then returns false`() {
        assertFalse(createSut().hasValidTemplate("Options: {options}"))
    }

    @Test
    fun `hasValidTemplate when options placeholder missing then returns false`() {
        assertFalse(createSut().hasValidTemplate("What is {question}?"))
    }

    @Test
    fun `hasValidTemplate when no placeholders then returns false`() {
        assertFalse(createSut().hasValidTemplate("plain text prompt"))
    }

    @Test
    fun `hasValidTemplate when empty string then returns false`() {
        assertFalse(createSut().hasValidTemplate(""))
    }
    // endregion
}
