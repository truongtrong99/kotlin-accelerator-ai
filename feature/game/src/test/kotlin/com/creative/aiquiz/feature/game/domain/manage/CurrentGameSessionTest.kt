package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.data.repo.question.QuestionExplanation
import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.data.model.LifelineState
import com.creative.aiquiz.data.model.LifelineType
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class CurrentGameSessionTest {

    // region Test Data
    private val mockExplanation = QuestionExplanation(
        explainForTrueAnswer = "Correct explanation",
        explainForWrongAnswers = mapOf("B" to "Wrong B", "C" to "Wrong C", "D" to "Wrong D"),
        aiHintMessage = "AI hint"
    )

    private val mockQuestion1 = QuizData(
        id = 1,
        question = "What is 2+2?",
        options = listOf("A", "B", "C", "D"),
        correctOption = "A",
        category = "Math",
        explanation = mockExplanation,
        language = "en",
        difficulty = QuestionDifficulty.EASY
    )

    private val mockQuestion2 = QuizData(
        id = 2,
        question = "What is the capital of France?",
        options = listOf("Paris", "London", "Berlin", "Madrid"),
        correctOption = "Paris",
        category = "Geography",
        explanation = mockExplanation,
        language = "en",
        difficulty = QuestionDifficulty.MEDIUM
    )

    private val mockQuestion3 = QuizData(
        id = 3,
        question = "What is quantum mechanics?",
        options = listOf("Physics", "Chemistry", "Biology", "Math"),
        correctOption = "Physics",
        category = "Science",
        explanation = mockExplanation,
        language = "en",
        difficulty = QuestionDifficulty.HARD
    )

    private val availableLifelines = persistentListOf(
        LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true),
        LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true),
        LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = false, isAvailable = true)
    )

    private val partiallyUsedLifelines = persistentListOf(
        LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = true, isAvailable = true),
        LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true),
        LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = false, isAvailable = true)
    )

    private val allUsedLifelines = persistentListOf(
        LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = true, isAvailable = true),
        LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = true, isAvailable = true),
        LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = true, isAvailable = true)
    )
    // endregion

    // region empty() Tests
    @Test
    fun `empty when called then returns empty session`() {
        val result = CurrentGameSession.empty()

        assertEquals("", result.sessionId)
        assertEquals(emptyList<QuizData>(), result.questions)
        assertEquals(0, result.currentQuestionIndex)
        assertEquals(emptyList<LifelineState>(), result.availableLifelines)
        assertEquals(0L, result.moneyEarned)
        assertEquals(0L, result.guaranteedAmount)
    }

    @Test
    fun `empty when called then session is not initialized`() {
        val result = CurrentGameSession.empty()
        assertFalse(result.isInitialized())
    }
    // endregion

    // region isInitialized() Tests
    @Test
    fun `isInitialized when questions list is empty then returns false`() {
        assertFalse(CurrentGameSession.empty().isInitialized())
    }

    @Test
    fun `isInitialized when questions list has one question then returns true`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertTrue(session.isInitialized())
    }

    @Test
    fun `isInitialized when questions list has multiple questions then returns true`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertTrue(session.isInitialized())
    }
    // endregion

    // region currentQuestion Tests
    @Test
    fun `currentQuestion when at first question then returns first question`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertEquals(mockQuestion1, session.currentQuestion)
    }

    @Test
    fun `currentQuestion when at middle question then returns correct question`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 1,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertEquals(mockQuestion2, session.currentQuestion)
    }

    @Test
    fun `currentQuestion when at last question then returns last question`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 2,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertEquals(mockQuestion3, session.currentQuestion)
    }

    @Test(expected = IndexOutOfBoundsException::class)
    fun `currentQuestion when index out of bounds then throws exception`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 5,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        session.currentQuestion
    }
    // endregion

    // region hasMoreQuestions() Tests
    @Test
    fun `hasMoreQuestions when at first of three questions then returns true`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertTrue(session.hasMoreQuestions())
    }

    @Test
    fun `hasMoreQuestions when at second of three questions then returns true`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 1,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertTrue(session.hasMoreQuestions())
    }

    @Test
    fun `hasMoreQuestions when at last question then returns false`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 2,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertFalse(session.hasMoreQuestions())
    }

    @Test
    fun `hasMoreQuestions when single question at index zero then returns false`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        assertFalse(session.hasMoreQuestions())
    }

    @Test
    fun `hasMoreQuestions when empty questions list then returns false`() {
        assertFalse(CurrentGameSession.empty().hasMoreQuestions())
    }
    // endregion

    // region withLifelineUsed() Tests
    @Test
    fun `withLifelineUsed when lifeline available then marks as used`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)
        val fiftyFiftyState = result.availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }
        assertTrue(fiftyFiftyState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when marking one lifeline then others remain unchanged`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)
        val audiencePollState = result.availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }
        val aiAssistantState = result.availableLifelines.find { it.type == LifelineType.AI_ASSISTANT }
        assertFalse(audiencePollState?.isUsed == true)
        assertFalse(aiAssistantState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when using multiple lifelines sequentially then all marked as used`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        val result = session
            .withLifelineUsed(LifelineType.FIFTY_FIFTY)
            .withLifelineUsed(LifelineType.AUDIENCE_POLL)
            .withLifelineUsed(LifelineType.AI_ASSISTANT)
        result.availableLifelines.forEach { lifeline -> assertTrue(lifeline.isUsed) }
    }

    @Test
    fun `withLifelineUsed when lifeline already used then remains used`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = partiallyUsedLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)
        val fiftyFiftyState = result.availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }
        assertTrue(fiftyFiftyState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when lifeline not in list then returns unchanged session`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = persistentListOf(
                LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true)
            ),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)
        assertEquals(1, result.availableLifelines.size)
        val audiencePollState = result.availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }
        assertFalse(audiencePollState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when called then returns new session instance`() {
        val session = CurrentGameSession(
            questions = persistentListOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)
        assertTrue(session !== result)
    }
    // endregion
}
