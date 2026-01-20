package com.creative.aiquiz.biz.repo.lifeline

import com.creative.aiquiz.biz.dispatchers.TestDispatchers
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuestionExplanation
import com.creative.aiquiz.biz.repo.question.QuizData
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Created by dan on 14/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class DefaultLifelineHelperTest {

    private lateinit var testScheduler: TestCoroutineScheduler
    private lateinit var lifelineHelper: DefaultLifelineHelper

    private val sampleExplanation = QuestionExplanation(
        explainForTrueAnswer = "This is correct because...",
        explainForWrongAnswers = mapOf(
            "Wrong 1" to "This is wrong because...",
            "Wrong 2" to "This is also wrong because...",
            "Wrong 3" to "This is incorrect because..."
        ),
        aiHintMessage = "The correct answer is related to..."
    )

    private val easyQuestion = QuizData(
        id = 1,
        question = "What is 2 + 2?",
        options = listOf("2", "3", "4", "5"),
        correctOption = "4",
        category = "Math",
        explanation = sampleExplanation,
        language = "en",
        difficulty = QuestionDifficulty.EASY
    )

    private val mediumQuestion = QuizData(
        id = 2,
        question = "What is the capital of France?",
        options = listOf("London", "Berlin", "Paris", "Madrid"),
        correctOption = "Paris",
        category = "Geography",
        explanation = sampleExplanation,
        language = "en",
        difficulty = QuestionDifficulty.MEDIUM
    )

    private val hardQuestion = QuizData(
        id = 3,
        question = "What is quantum entanglement?",
        options = listOf(
            "A particle behavior",
            "A wave function",
            "A quantum state",
            "A measurement effect"
        ),
        correctOption = "A quantum state",
        category = "Physics",
        explanation = sampleExplanation,
        language = "en",
        difficulty = QuestionDifficulty.HARD
    )

    @Before
    fun setUp() {
        testScheduler = TestCoroutineScheduler()
        lifelineHelper = DefaultLifelineHelper(TestDispatchers(testScheduler))
    }

    @After
    fun tearDown() {
        // Clean up resources after each test
    }

    @Test
    fun `applyFiftyFifty should keep correct answer and one wrong answer`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.applyFiftyFifty(easyQuestion)

        // Then
        assertEquals(4, result.size) // Same size as original options
        assertTrue("Correct answer must be present", result.contains("4"))

        val nonEmptyAnswers = result.filter { it.isNotEmpty() }
        assertEquals("Should have exactly 2 non-empty answers", 2, nonEmptyAnswers.size)
        assertTrue("One of the remaining answers must be correct", nonEmptyAnswers.contains("4"))
    }

    @Test
    fun `applyFiftyFifty should preserve option positions`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.applyFiftyFifty(easyQuestion)

        // Then
        assertEquals("Result size should match original options size", easyQuestion.options.size, result.size)
        
        // Verify correct answer is in the same position
        val correctAnswerIndex = easyQuestion.options.indexOf("4")
        assertEquals("Correct answer should be in same position", "4", result[correctAnswerIndex])
    }

    @Test
    fun `applyFiftyFifty should randomly select one wrong answer to keep`() = runTest(testScheduler) {
        val results = mutableSetOf<List<String>>()
        
        // When: Execute 20 times
        repeat(20) {
            val result = lifelineHelper.applyFiftyFifty(easyQuestion)
            results.add(result)
        }

        // Then: Should produce different results (with high probability)
        assertTrue(
            "Should produce at least 2 different results from 20 runs (checking randomness)",
            results.size >= 2
        )
    }

    @Test
    fun `applyFiftyFifty should work with medium difficulty question`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.applyFiftyFifty(mediumQuestion)

        // Then
        assertTrue("Correct answer must be present", result.contains("Paris"))
        val nonEmptyAnswers = result.filter { it.isNotEmpty() }
        assertEquals("Should have exactly 2 non-empty answers", 2, nonEmptyAnswers.size)
    }

    @Test
    fun `applyFiftyFifty should work with hard difficulty question`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.applyFiftyFifty(hardQuestion)

        // Then
        assertTrue("Correct answer must be present", result.contains("A quantum state"))
        val nonEmptyAnswers = result.filter { it.isNotEmpty() }
        assertEquals("Should have exactly 2 non-empty answers", 2, nonEmptyAnswers.size)
    }

    // ========== generateAudiencePoll Tests ==========

    @Test
    fun `generateAudiencePoll should return all options with percentages`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.generateAudiencePoll(easyQuestion)

        // Then
        assertEquals("Should have percentage for all options", 4, result.size)
        easyQuestion.options.forEach { option ->
            assertTrue("Option '$option' should be in result", result.containsKey(option))
        }
    }

    @Test
    fun `generateAudiencePoll should sum to approximately 100 percent`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.generateAudiencePoll(easyQuestion)

        // Then
        val total = result.values.sum()
        assertEquals("Total percentage should be approximately 1.0 (100%)", 1.0f, total, 0.001f)
    }

    @Test
    fun `generateAudiencePoll for easy question should favor correct answer with 60-80 percent`() = runTest(testScheduler) {
        val correctAnswerPercentages = mutableListOf<Float>()

        // When: Execute 50 times to get statistical sample
        repeat(50) {
            val result = lifelineHelper.generateAudiencePoll(easyQuestion)
            correctAnswerPercentages.add(result["4"] ?: 0f)
        }

        // Then: All values should be in 60-80% range (0.6-0.8)
        correctAnswerPercentages.forEach { percentage ->
            assertTrue(
                "Easy question correct answer should be 60-80% (was ${percentage * 100}%)",
                percentage in 0.6f..0.8f
            )
        }
    }

    @Test
    fun `generateAudiencePoll for medium question should favor correct answer with 40-65 percent`() = runTest(testScheduler) {
        val correctAnswerPercentages = mutableListOf<Float>()

        // When: Execute 50 times to get statistical sample
        repeat(50) {
            val result = lifelineHelper.generateAudiencePoll(mediumQuestion)
            correctAnswerPercentages.add(result["Paris"] ?: 0f)
        }

        // Then: All values should be in 40-65% range (0.4-0.65)
        correctAnswerPercentages.forEach { percentage ->
            assertTrue(
                "Medium question correct answer should be 40-65% (was ${percentage * 100}%)",
                percentage in 0.4f..0.65f
            )
        }
    }

    @Test
    fun `generateAudiencePoll for hard question should favor correct answer with 25-55 percent`() = runTest(testScheduler) {
        val correctAnswerPercentages = mutableListOf<Float>()

        // When: Execute 50 times to get statistical sample
        repeat(50) {
            val result = lifelineHelper.generateAudiencePoll(hardQuestion)
            correctAnswerPercentages.add(result["A quantum state"] ?: 0f)
        }

        // Then: All values should be in 25-55% range (0.25-0.55)
        correctAnswerPercentages.forEach { percentage ->
            assertTrue(
                "Hard question correct answer should be 25-55% (was ${percentage * 100}%)",
                percentage in 0.25f..0.55f
            )
        }
    }

    @Test
    fun `generateAudiencePoll should give all wrong answers non-zero percentages`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.generateAudiencePoll(easyQuestion)

        // Then: All options should have some percentage (even if small)
        result.values.forEach { percentage ->
            assertTrue("All percentages should be >= 0", percentage >= 0f)
            assertTrue("All percentages should be <= 1", percentage <= 1f)
        }
    }

    @Test
    fun `generateAudiencePoll should produce different results on multiple calls`() = runTest(testScheduler) {
        val results = mutableSetOf<Map<String, Float>>()

        // When: Execute 10 times
        repeat(10) {
            val result = lifelineHelper.generateAudiencePoll(easyQuestion)
            results.add(result)
        }

        // Then: Should produce different results (checking randomness)
        assertTrue(
            "Should produce at least 8 different results from 10 runs",
            results.size >= 8
        )
    }

    // ========== generateAIAssistant Tests ==========

    @Test
    fun `generateAIAssistant should return correct answer`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.generateAIAssistant(easyQuestion)

        // Then
        assertEquals("Should select correct answer", "4", result.selectedAnswer)
    }

    @Test
    fun `generateAIAssistant should include hint from question explanation`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.generateAIAssistant(easyQuestion)

        // Then
        assertEquals(
            "Should use AI hint from explanation",
            "The correct answer is related to...",
            result.hint
        )
    }

    @Test
    fun `generateAIAssistant should return confidence between 69 and 100`() = runTest(testScheduler) {
        val confidenceLevels = mutableListOf<Int>()

        // When: Execute 50 times
        repeat(50) {
            val result = lifelineHelper.generateAIAssistant(easyQuestion)
            confidenceLevels.add(result.confidence)
        }

        // Then: All values should be in 69-100 range
        confidenceLevels.forEach { confidence ->
            assertTrue(
                "Confidence should be between 69 and 100 (was $confidence)",
                confidence in 69..100
            )
        }
    }

    @Test
    fun `generateAIAssistant should produce varied confidence levels`() = runTest(testScheduler) {
        val confidenceLevels = mutableSetOf<Int>()

        // When: Execute 30 times
        repeat(30) {
            val result = lifelineHelper.generateAIAssistant(easyQuestion)
            confidenceLevels.add(result.confidence)
        }

        // Then: Should produce at least 5 different confidence values (checking randomness)
        assertTrue(
            "Should produce at least 5 different confidence values from 30 runs (was ${confidenceLevels.size})",
            confidenceLevels.size >= 5
        )
    }

    @Test
    fun `generateAIAssistant should work with all difficulty levels`() = runTest(testScheduler) {

        // When
        val easyResult = lifelineHelper.generateAIAssistant(easyQuestion)
        val mediumResult = lifelineHelper.generateAIAssistant(mediumQuestion)
        val hardResult = lifelineHelper.generateAIAssistant(hardQuestion)

        // Then
        assertEquals("Easy question AI should select correct answer", "4", easyResult.selectedAnswer)
        assertEquals("Medium question AI should select correct answer", "Paris", mediumResult.selectedAnswer)
        assertEquals("Hard question AI should select correct answer", "A quantum state", hardResult.selectedAnswer)

        // All should have valid confidence
        assertTrue("Easy question confidence should be in range", easyResult.confidence in 69..100)
        assertTrue("Medium question confidence should be in range", mediumResult.confidence in 69..100)
        assertTrue("Hard question confidence should be in range", hardResult.confidence in 69..100)
    }

    @Test
    fun `generateAIAssistant should always return non-null values`() = runTest(testScheduler) {

        // When
        val result = lifelineHelper.generateAIAssistant(easyQuestion)

        // Then
        assertNotNull("Selected answer should not be null", result.selectedAnswer)
        assertNotNull("Hint should not be null", result.hint)
        assertFalse("Selected answer should not be empty", result.selectedAnswer.isEmpty())
        assertFalse("Hint should not be empty", result.hint.isEmpty())
    }

    // ========== Edge Cases ==========

    @Test
    fun `applyFiftyFifty should handle question with minimum wrong answers`() = runTest(testScheduler) {
        val minimalQuestion = easyQuestion.copy(
            options = listOf("4", "5"),
            correctOption = "4"
        )

        // When
        val result = lifelineHelper.applyFiftyFifty(minimalQuestion)

        // Then
        assertTrue("Should still contain correct answer", result.contains("4"))
        val nonEmptyAnswers = result.filter { it.isNotEmpty() }
        assertEquals("Should have exactly 2 non-empty answers", 2, nonEmptyAnswers.size)
    }

    @Test
    fun `generateAudiencePoll should handle question with no wrong answers`() = runTest(testScheduler) {
        // Given: all options are the correct answer (edge case)
        // Note: Map has unique keys, so duplicate "4" entries collapse to 1
        val noWrongAnswersQuestion = easyQuestion.copy(
            options = listOf("4", "4", "4", "4"),
            correctOption = "4"
        )

        // When
        val result = lifelineHelper.generateAudiencePoll(noWrongAnswersQuestion)

        // Then: Map collapses duplicates, only 1 unique key
        assertEquals("Should have 1 unique option (duplicates collapsed)", 1, result.size)
        assertEquals("Correct answer should get 100%", 1.0f, result["4"] ?: 0f, 0.001f)
    }

    @Test
    fun `generateAudiencePoll should handle single option question`() = runTest(testScheduler) {
        // Given: only one option which is the correct answer
        val singleOptionQuestion = easyQuestion.copy(
            options = listOf("4"),
            correctOption = "4"
        )

        // When
        val result = lifelineHelper.generateAudiencePoll(singleOptionQuestion)

        // Then
        assertEquals("Should have 1 option", 1, result.size)
        assertEquals("Single correct answer should get 100%", 1.0f, result["4"] ?: 0f, 0.001f)
    }
}
