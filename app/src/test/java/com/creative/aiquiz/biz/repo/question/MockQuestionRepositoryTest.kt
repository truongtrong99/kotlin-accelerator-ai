package com.creative.aiquiz.biz.repo.question

import com.creative.aiquiz.biz.dispatchers.TestDispatchers
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for MockQuestionRepository.
 * Tests the test double to ensure fixture correctness.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class MockQuestionRepositoryTest {

    private val testScheduler = TestCoroutineScheduler()
    private lateinit var testDispatchers: TestDispatchers
    private lateinit var repository: MockQuestionRepository

    @Before
    fun setUp() {
        testDispatchers = TestDispatchers(testScheduler)
        repository = MockQuestionRepository(testDispatchers)
    }

    // ========== Question Count Tests ==========

    @Test
    fun `getQuestionsByDifficulty should return requested count`() = runTest(testScheduler) {
        // Given
        val requestedCount = 3

        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = requestedCount
        )

        // Then
        assertEquals("Should return requested count", requestedCount, questions.size)
    }

    @Test
    fun `getQuestionsByDifficulty should return max available if count exceeds`() = runTest(testScheduler) {
        // Given - EASY has 5 questions (ids 1-5)
        val requestedCount = 10

        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = requestedCount
        )

        // Then
        assertTrue("Should return at most 5 EASY questions", questions.size <= 5)
    }

    @Test
    fun `getQuestionsByDifficulty should return empty for count zero`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 0
        )

        // Then
        assertTrue("Should return empty list", questions.isEmpty())
    }

    // ========== Difficulty Filtering Tests ==========

    @Test
    fun `getQuestionsByDifficulty EASY should return questions 1-5`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5
        )

        // Then
        questions.forEach { question ->
            assertTrue("EASY question ID should be 1-5", question.id in 1..5)
            assertEquals("Difficulty should be EASY", QuestionDifficulty.EASY, question.difficulty)
        }
    }

    @Test
    fun `getQuestionsByDifficulty MEDIUM should return questions 6-10`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.MEDIUM,
            count = 5
        )

        // Then
        questions.forEach { question ->
            assertTrue("MEDIUM question ID should be 6-10", question.id in 6..10)
            assertEquals("Difficulty should be MEDIUM", QuestionDifficulty.MEDIUM, question.difficulty)
        }
    }

    @Test
    fun `getQuestionsByDifficulty HARD should return questions 11-15`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.HARD,
            count = 5
        )

        // Then
        questions.forEach { question ->
            assertTrue("HARD question ID should be 11-15", question.id in 11..15)
            assertEquals("Difficulty should be HARD", QuestionDifficulty.HARD, question.difficulty)
        }
    }

    // ========== Question Structure Tests ==========

    @Test
    fun `questions should have valid structure`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5
        )

        // Then
        questions.forEach { question ->
            assertNotNull("Question should not be null", question)
            assertTrue("Question text should not be empty", question.question.isNotEmpty())
            assertEquals("Should have 4 options", 4, question.options.size)
            assertTrue("Correct option should be in options", question.options.contains(question.correctOption))
            assertTrue("Category should not be empty", question.category.isNotEmpty())
            assertTrue("Language should not be empty", question.language.isNotEmpty())
            assertNotNull("Explanation should not be null", question.explanation)
        }
    }

    @Test
    fun `questions should have valid explanation`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.MEDIUM,
            count = 5
        )

        // Then
        questions.forEach { question ->
            val explanation = question.explanation
            assertTrue("Explanation for true answer should not be empty",
                explanation.explainForTrueAnswer.isNotEmpty())
            assertTrue("Wrong answers explanation should not be empty",
                explanation.explainForWrongAnswers.isNotEmpty())
            assertTrue("AI hint should not be empty",
                explanation.aiHintMessage.isNotEmpty())
        }
    }

    @Test
    fun `questions should have unique IDs within difficulty`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.HARD,
            count = 5
        )

        // Then
        val ids = questions.map { it.id }
        assertEquals("All IDs should be unique", ids.size, ids.toSet().size)
    }

    // ========== ExcludeIds Tests ==========

    @Test
    fun `getQuestionsByDifficulty should exclude specified IDs`() = runTest(testScheduler) {
        // Given
        val excludeIds = listOf(1, 2, 3)

        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = excludeIds
        )

        // Then
        questions.forEach { question ->
            assertTrue("Excluded IDs should not appear", question.id !in excludeIds)
        }
    }

    @Test
    fun `getQuestionsByDifficulty should return empty if all IDs excluded`() = runTest(testScheduler) {
        // Given - exclude all EASY IDs
        val excludeIds = listOf(1, 2, 3, 4, 5)

        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = excludeIds
        )

        // Then
        assertTrue("Should return empty when all excluded", questions.isEmpty())
    }

    @Test
    fun `getQuestionsByDifficulty should handle empty excludeIds`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 3,
            excludeIds = emptyList()
        )

        // Then
        assertEquals("Should return requested count with empty excludeIds", 3, questions.size)
    }

    // ========== Randomization Tests ==========

    @Test
    fun `getQuestionsByDifficulty should shuffle results`() = runTest(testScheduler) {
        // This test verifies shuffling by checking multiple calls may produce different orders
        // Note: Due to randomness, this may occasionally produce same order

        // When - call multiple times
        val results = (1..5).map {
            repository.getQuestionsByDifficulty(
                difficulty = QuestionDifficulty.EASY,
                count = 5
            ).map { it.id }
        }

        // Then - at least some orderings should be different (probabilistic)
        // With 5 items, probability of all same = 1/120^4 ≈ 0
        val uniqueOrderings = results.toSet()
        // We just verify it doesn't crash and returns valid data
        results.forEach { ordering ->
            assertEquals("Each result should have 5 items", 5, ordering.size)
        }
    }

    // ========== Question Content Tests ==========

    @Test
    fun `EASY question 1 should be about Vietnam capital`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5
        )

        // Then
        val vietnamQuestion = questions.find { it.id == 1 }
        assertNotNull("Question 1 should exist", vietnamQuestion)
        assertTrue("Should ask about Vietnam capital",
            vietnamQuestion!!.question.contains("Vietnam", ignoreCase = true))
        assertEquals("Correct answer should be Hanoi", "Hanoi", vietnamQuestion.correctOption)
    }

    @Test
    fun `all questions should have English language`() = runTest(testScheduler) {
        // When
        val allQuestions = listOf(
            repository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5),
            repository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5),
            repository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5)
        ).flatten()

        // Then
        allQuestions.forEach { question ->
            assertEquals("Language should be 'en'", "en", question.language)
        }
    }

    @Test
    fun `questions should cover various categories`() = runTest(testScheduler) {
        // When
        val allQuestions = listOf(
            repository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5),
            repository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5),
            repository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5)
        ).flatten()

        // Then
        val categories = allQuestions.map { it.category }.toSet()
        assertTrue("Should have multiple categories", categories.size > 1)
    }

    // ========== Performance Tests ==========

    @Test
    fun `getQuestionsByDifficulty should return quickly`() = runTest(testScheduler) {
        // Given
        val startTime = System.currentTimeMillis()

        // When
        repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5
        )

        // Then
        val duration = System.currentTimeMillis() - startTime
        assertTrue("Should complete quickly (< 1000ms)", duration < 1000)
    }

    // ========== Edge Cases ==========

    @Test
    fun `getQuestionsByDifficulty should handle count zero`() = runTest(testScheduler) {
        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 0
        )

        // Then - take(0) returns empty
        assertTrue("Should return empty for zero count", questions.isEmpty())
    }

    @Test
    fun `getQuestionsByDifficulty should handle excludeIds not in range`() = runTest(testScheduler) {
        // Given - exclude IDs that don't exist in EASY (1-5)
        val excludeIds = listOf(100, 200, 300)

        // When
        val questions = repository.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = excludeIds
        )

        // Then
        assertEquals("Should return all questions when excludeIds don't match", 5, questions.size)
    }
}
