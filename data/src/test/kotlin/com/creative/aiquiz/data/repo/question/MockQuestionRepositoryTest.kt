package com.creative.aiquiz.data.repo.question

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [MockQuestionRepository].
 * Verifies question retrieval by difficulty and exclusion logic.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class MockQuestionRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var sut: MockQuestionRepository

    @Before
    fun setup() {
        val dispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
        }
        sut = MockQuestionRepository(dispatchers)
    }

    // region getQuestionsByDifficulty - EASY Tests

    @Test
    fun `getQuestionsByDifficulty when difficulty is EASY then returns questions with IDs 1 to 5`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = emptyList()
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
            excludeIds = emptyList()
        )

        assertEquals(3, result.size)
        result.forEach { question ->
            assertTrue(question.id in 1..5)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when EASY with excludeIds then filters out excluded questions`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = listOf(1, 3, 5)
        )

        assertEquals(2, result.size)
        result.forEach { question ->
            assertTrue(question.id in listOf(2, 4))
        }
    }

    @Test
    fun `getQuestionsByDifficulty when EASY and count exceeds available then returns all available`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 10,
            excludeIds = emptyList()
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
            excludeIds = emptyList()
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
            excludeIds = emptyList()
        )

        assertEquals(2, result.size)
        result.forEach { question ->
            assertTrue(question.id in 6..10)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when MEDIUM with excludeIds then filters correctly`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.MEDIUM,
            count = 5,
            excludeIds = listOf(6, 8, 10)
        )

        assertEquals(2, result.size)
        result.forEach { question ->
            assertTrue(question.id in listOf(7, 9))
        }
    }

    // endregion

    // region getQuestionsByDifficulty - HARD Tests

    @Test
    fun `getQuestionsByDifficulty when difficulty is HARD then returns questions with IDs 11 to 15`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.HARD,
            count = 5,
            excludeIds = emptyList()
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
            excludeIds = emptyList()
        )

        assertEquals(1, result.size)
        assertTrue(result[0].id in 11..15)
    }

    @Test
    fun `getQuestionsByDifficulty when HARD with excludeIds then filters correctly`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.HARD,
            count = 5,
            excludeIds = listOf(11, 13, 15)
        )

        assertEquals(2, result.size)
        result.forEach { question ->
            assertTrue(question.id in listOf(12, 14))
        }
    }

    // endregion

    // region Question Content Validation Tests

    @Test
    fun `getQuestionsByDifficulty when EASY then all questions have required fields`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = emptyList()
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
                excludeIds = emptyList()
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
            excludeIds = emptyList()
        )

        assertEquals(0, result.size)
    }

    @Test
    fun `getQuestionsByDifficulty when all questions excluded then returns empty list`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = listOf(1, 2, 3, 4, 5)
        )

        assertEquals(0, result.size)
    }

    @Test
    fun `getQuestionsByDifficulty when excludeIds contains non-existent IDs then ignores them`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = listOf(99, 100, 200)
        )

        // Should return all 5 easy questions (IDs 99, 100, 200 don't exist)
        assertEquals(5, result.size)
    }

    @Test
    fun `getQuestionsByDifficulty when excludeIds from different difficulty then does not affect result`() = runTest {
        // Exclude MEDIUM question IDs while fetching EASY questions
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.EASY,
            count = 5,
            excludeIds = listOf(6, 7, 8, 9, 10) // MEDIUM IDs
        )

        // Should return all 5 easy questions (exclusion doesn't apply)
        assertEquals(5, result.size)
        result.forEach { question ->
            assertTrue(question.id in 1..5)
        }
    }

    @Test
    fun `getQuestionsByDifficulty when partial exclusion then returns remaining questions`() = runTest {
        val result = sut.getQuestionsByDifficulty(
            difficulty = QuestionDifficulty.MEDIUM,
            count = 10,
            excludeIds = listOf(7, 9)
        )

        // 5 MEDIUM questions total, exclude 2, should get 3
        assertEquals(3, result.size)
        result.forEach { question ->
            assertFalse(question.id in listOf(7, 9))
            assertTrue(question.id in listOf(6, 8, 10))
        }
    }

    // endregion
}
