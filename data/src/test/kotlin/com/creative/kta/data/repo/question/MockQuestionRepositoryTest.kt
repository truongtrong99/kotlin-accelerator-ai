package com.creative.kta.data.repo.question

import com.creative.kta.domain.model.question.QuestionDifficulty
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class MockQuestionRepositoryTest {

    private lateinit var sut: MockQuestionRepository

    @Before
    fun setup() {
        sut = MockQuestionRepository()
    }

    // region getQuestionsByDifficulty - EASY Tests

    @Test
    fun `getQuestionsByDifficulty when difficulty is EASY then returns questions with IDs 1 to 5`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
        )

        assertEquals(5, result.size)
        result.forEach { question ->
            assertTrue(question.id in 1..5)
            assertEquals(QuestionDifficulty.EASY, question.difficulty)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when EASY and count is 3 then returns 3 questions`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 3,
        )

        assertEquals(3, result.size)
        result.forEach { question ->
            assertTrue(question.id in 1..5)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when EASY and count exceeds available then returns all available`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 10,
        )

        // Only 5 easy questions available (IDs 1-5)
        assertEquals(5, result.size)
    }

    // endregion

    // region getQuestionsByDifficulty - MEDIUM Tests

    @Test
    fun `getQuestionsByDifficulty when difficulty is MEDIUM then returns questions with IDs 6 to 10`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.MEDIUM,
            count = 5,
        )

        assertEquals(5, result.size)
        result.forEach { question ->
            assertTrue(question.id in 6..10)
            assertEquals(QuestionDifficulty.MEDIUM, question.difficulty)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when MEDIUM and count is 2 then returns 2 questions`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.MEDIUM,
            count = 2,
        )

        assertEquals(2, result.size)
        result.forEach { question ->
            assertTrue(question.id in 6..10)
        }
    }

    // endregion

    // region getQuestionsByDifficulty - HARD Tests

    @Test
    fun `getQuestionsByDifficulty when difficulty is HARD then returns questions with IDs 11 to 15`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.HARD,
            count = 5,
        )

        assertEquals(5, result.size)
        result.forEach { question ->
            assertTrue(question.id in 11..15)
            assertEquals(QuestionDifficulty.HARD, question.difficulty)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when HARD and count is 1 then returns 1 question`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.HARD,
            count = 1,
        )

        assertEquals(1, result.size)
        assertTrue(result[0].id in 11..15)
    }

    // endregion

    // region Question Content Validation Tests

    @Test
    fun `getQuestionsByDifficulty when EASY then all questions have required fields`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
        )

        result.forEach { question ->
            assertTrue(question.question.isNotEmpty())
            assertEquals(4, question.options.size)
            assertTrue(question.correctOption.isNotEmpty())
            assertTrue(question.category.isNotEmpty())
            assertEquals("en", question.language)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when any difficulty then correctOption is in options list`() = runTest {
        val difficulties = listOf(QuestionDifficulty.EASY, QuestionDifficulty.MEDIUM, QuestionDifficulty.HARD)

        difficulties.forEach { difficulty ->
            val result = sut.getQuestionsByDifficulty(
                difficulty = difficulty,
                count = 5,
            )

            result.forEach { question ->
                assertTrue(
                    "Question ${question.id}: correctOption '${question.correctOption}' not in options ${question.options}",
                    question.correctOption in question.options
                )
            }
        }
    }

    // endregion

    // region Edge Cases

    @Test
    fun `getQuestionsByDifficulty when count is 0 then returns empty list`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 0,
        )

        assertEquals(0, result.size)
    }

    // endregion

    // region newGameQuestions Tests

    @Test
    fun `newGameQuestions returns questions from all difficulty levels`() = runTest {
        val result = sut.newGameQuestions()

        assertTrue(result.isNotEmpty())
        val difficulties = result.map { it.difficulty }.toSet()
        assertTrue(difficulties.size > 1)
    }

    // endregion
}
