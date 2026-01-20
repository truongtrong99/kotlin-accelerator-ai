package com.creative.aiquiz.biz.notification

import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.util.MockDataFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for DailyQuizWorker domain logic.
 *
 * Note: Testing CoroutineWorker requires WorkManager test infrastructure.
 * These tests focus on notification content and data handling logic.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class DailyQuizWorkerTest {

    // ========== Constants Tests ==========

    @Test
    fun `NOTIFICATION_ID should be constant 8888`() {
        assertEquals("Notification ID should be 8888", 8888, DailyQuizWorker.NOTIFICATION_ID)
    }

    // ========== Question Difficulty Tests ==========

    @Test
    fun `difficulty list should contain EASY MEDIUM HARD`() {
        // The worker randomly selects from these difficulties
        val difficulties = listOf(
            QuestionDifficulty.EASY,
            QuestionDifficulty.MEDIUM,
            QuestionDifficulty.HARD
        )

        assertEquals("Should have 3 difficulties", 3, difficulties.size)
        assertTrue("Should contain EASY", difficulties.contains(QuestionDifficulty.EASY))
        assertTrue("Should contain MEDIUM", difficulties.contains(QuestionDifficulty.MEDIUM))
        assertTrue("Should contain HARD", difficulties.contains(QuestionDifficulty.HARD))
    }

    @Test
    fun `QuestionDifficulty EASY should have correct value`() {
        assertEquals("EASY value should be 'easy'", "easy", QuestionDifficulty.EASY.value)
    }

    @Test
    fun `QuestionDifficulty MEDIUM should have correct value`() {
        assertEquals("MEDIUM value should be 'medium'", "medium", QuestionDifficulty.MEDIUM.value)
    }

    @Test
    fun `QuestionDifficulty HARD should have correct value`() {
        assertEquals("HARD value should be 'hard'", "hard", QuestionDifficulty.HARD.value)
    }

    // ========== Notification Content Tests ==========

    @Test
    fun `notification options should format with letter prefixes`() {
        // Given - simulating the worker's option formatting
        val options = listOf("Paris", "London", "Berlin", "Madrid")

        // When - format as worker does
        val optionsText = options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }.joinToString("\n")

        // Then
        assertEquals("Should format correctly",
            "A) Paris\nB) London\nC) Berlin\nD) Madrid",
            optionsText)
    }

    @Test
    fun `notification options formatting should handle 4 options`() {
        // Given
        val options = listOf("Opt1", "Opt2", "Opt3", "Opt4")

        // When
        val formatted = options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }

        // Then
        assertEquals("Should have 4 formatted options", 4, formatted.size)
        assertEquals("First should be A)", "A) Opt1", formatted[0])
        assertEquals("Last should be D)", "D) Opt4", formatted[3])
    }

    @Test
    fun `notification options formatting should handle empty list`() {
        // Given
        val options = emptyList<String>()

        // When
        val optionsText = options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }.joinToString("\n")

        // Then
        assertEquals("Empty options should produce empty string", "", optionsText)
    }

    @Test
    fun `notification options formatting should handle special characters`() {
        // Given
        val options = listOf(
            "2 + 2 = ?",
            "a < b & b > c",
            "It's \"quoted\"",
            "Unicode \u00A9"
        )

        // When
        val formatted = options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }

        // Then
        formatted.forEach { assertNotNull(it) }
        assertTrue("Should contain special chars", formatted[0].contains("+"))
        assertTrue("Should contain ampersand", formatted[1].contains("&"))
    }

    // ========== Question Data Tests ==========

    @Test
    fun `QuizData should have all required fields`() {
        // Given
        val question = MockDataFactory.createQuizData()

        // Then
        assertNotNull("ID should not be null", question.id)
        assertNotNull("Question text should not be null", question.question)
        assertNotNull("Options should not be null", question.options)
        assertNotNull("Correct option should not be null", question.correctOption)
        assertNotNull("Category should not be null", question.category)
        assertNotNull("Language should not be null", question.language)
        assertNotNull("Difficulty should not be null", question.difficulty)
        assertNotNull("Explanation should not be null", question.explanation)
    }

    @Test
    fun `QuizData options should contain correct option`() {
        // Given
        val question = MockDataFactory.createQuizData(
            options = listOf("A", "B", "C", "D"),
            correctOption = "B"
        )

        // Then
        assertTrue("Options should contain correct option",
            question.options.contains(question.correctOption))
    }

    @Test
    fun `QuizData should have 4 options`() {
        // Given
        val question = MockDataFactory.createQuizData()

        // Then
        assertEquals("Should have 4 options", 4, question.options.size)
    }

    // ========== hasNotificationPermission Tests ==========

    @Test
    fun `hasNotificationPermission function should exist`() {
        // This is a compile-time check that the function exists
        // The actual permission check requires Context which we can't easily test

        // Verify the function signature by referencing it
        val functionRef: (android.content.Context) -> Boolean = ::hasNotificationPermission
        assertNotNull("Function should exist", functionRef)
    }

    // ========== Worker Result Tests ==========

    @Test
    fun `Result success should indicate successful work`() {
        // Testing the expected return type behavior
        val success = androidx.work.ListenableWorker.Result.success()
        val retry = androidx.work.ListenableWorker.Result.retry()
        val failure = androidx.work.ListenableWorker.Result.failure()

        assertNotNull("Success result should not be null", success)
        assertNotNull("Retry result should not be null", retry)
        assertNotNull("Failure result should not be null", failure)

        // Results should be distinct
        assertTrue("Success should not equal retry", success != retry)
        assertTrue("Success should not equal failure", success != failure)
        assertTrue("Retry should not equal failure", retry != failure)
    }

    // ========== Notification Channel Tests ==========

    @Test
    fun `NotificationChannelManager DAILY_QUIZ_CHANNEL_ID should be defined`() {
        // Verify constant exists
        val channelId = NotificationChannelManager.DAILY_QUIZ_CHANNEL_ID
        assertNotNull("Channel ID should be defined", channelId)
        assertTrue("Channel ID should not be empty", channelId.isNotEmpty())
    }

    // ========== Random Difficulty Selection Tests ==========

    @Test
    fun `random selection from difficulties should always be valid`() {
        // Given
        val difficulties = listOf(
            QuestionDifficulty.EASY,
            QuestionDifficulty.MEDIUM,
            QuestionDifficulty.HARD
        )

        // When - simulate multiple random selections
        repeat(100) {
            val selected = difficulties.random()

            // Then
            assertTrue("Selected should be a valid difficulty",
                selected in difficulties)
        }
    }

    // ========== Question Formatting for Notification ==========

    @Test
    fun `notification text should combine question and options`() {
        // Given
        val question = MockDataFactory.createQuizData(
            question = "What is the capital of France?",
            options = listOf("Paris", "London", "Berlin", "Madrid")
        )

        // When - format as notification does
        val optionsText = question.options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }.joinToString("\n")
        val fullText = "${question.question}\n\n$optionsText"

        // Then
        assertTrue("Should contain question", fullText.contains(question.question))
        assertTrue("Should contain A) option", fullText.contains("A) Paris"))
        assertTrue("Should contain D) option", fullText.contains("D) Madrid"))
    }

    @Test
    fun `very long question should be handled`() {
        // Given
        val longQuestion = "Q".repeat(500)
        val question = MockDataFactory.createQuizData(question = longQuestion)

        // When - format
        val optionsText = question.options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }.joinToString("\n")

        // Then
        assertNotNull("Should handle long question", optionsText)
        assertEquals("Question should preserve length", 500, question.question.length)
    }

    @Test
    fun `options with varying lengths should be handled`() {
        // Given
        val options = listOf(
            "A",
            "Longer option B",
            "A very very long option C that extends beyond normal",
            "D"
        )

        // When
        val formatted = options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }.joinToString("\n")

        // Then
        val lines = formatted.split("\n")
        assertEquals("Should have 4 lines", 4, lines.size)
    }
}
