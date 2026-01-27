package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.data.repo.question.QuestionExplanation
import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineState
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineType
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

    private val availableLifelines = listOf(
        LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true),
        LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true),
        LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = false, isAvailable = true)
    )

    private val partiallyUsedLifelines = listOf(
        LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = true, isAvailable = true),
        LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true),
        LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = false, isAvailable = true)
    )

    private val allUsedLifelines = listOf(
        LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = true, isAvailable = true),
        LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = true, isAvailable = true),
        LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = true, isAvailable = true)
    )

    private val unavailableLifelines = listOf(
        LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = false),
        LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = false),
        LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = false, isAvailable = false)
    )
    // endregion

    // region empty() Tests
    @Test
    fun `empty when called then returns empty session`() {
        // When
        val result = CurrentGameSession.empty()

        // Then
        assertEquals("", result.sessionId)
        assertEquals(emptyList<QuizData>(), result.questions)
        assertEquals(0, result.currentQuestionIndex)
        assertEquals(emptyList<LifelineState>(), result.availableLifelines)
        assertEquals(0L, result.moneyEarned)
        assertEquals(0L, result.guaranteedAmount)
        assertEquals(GamePhase.NotStarted, result.gamePhase)
        assertEquals(UIOverlay.None, result.uiOverlay)
        assertEquals(0, result.watchAdCount)
    }

    @Test
    fun `empty when called then session is not initialized`() {
        // When
        val result = CurrentGameSession.empty()

        // Then
        assertFalse(result.isInitialized())
    }
    // endregion

    // region isInitialized() Tests
    @Test
    fun `isInitialized when questions list is empty then returns false`() {
        // Given
        val session = CurrentGameSession.empty()

        // When
        val result = session.isInitialized()

        // Then
        assertFalse(result)
    }

    @Test
    fun `isInitialized when questions list has one question then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.isInitialized()

        // Then
        assertTrue(result)
    }

    @Test
    fun `isInitialized when questions list has multiple questions then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.isInitialized()

        // Then
        assertTrue(result)
    }
    // endregion

    // region currentQuestion Tests
    @Test
    fun `currentQuestion when at first question then returns first question`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.currentQuestion

        // Then
        assertEquals(mockQuestion1, result)
    }

    @Test
    fun `currentQuestion when at middle question then returns correct question`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 1,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.currentQuestion

        // Then
        assertEquals(mockQuestion2, result)
    }

    @Test
    fun `currentQuestion when at last question then returns last question`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 2,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.currentQuestion

        // Then
        assertEquals(mockQuestion3, result)
    }

    @Test(expected = IndexOutOfBoundsException::class)
    fun `currentQuestion when index out of bounds then throws exception`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 5,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        session.currentQuestion
    }
    // endregion

    // region hasMoreQuestions() Tests
    @Test
    fun `hasMoreQuestions when at first of three questions then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.hasMoreQuestions()

        // Then
        assertTrue(result)
    }

    @Test
    fun `hasMoreQuestions when at second of three questions then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 1,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.hasMoreQuestions()

        // Then
        assertTrue(result)
    }

    @Test
    fun `hasMoreQuestions when at last question then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 2,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.hasMoreQuestions()

        // Then
        assertFalse(result)
    }

    @Test
    fun `hasMoreQuestions when single question at index zero then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )

        // When
        val result = session.hasMoreQuestions()

        // Then
        assertFalse(result)
    }

    @Test
    fun `hasMoreQuestions when empty questions list then returns false`() {
        // Given
        val session = CurrentGameSession.empty()

        // When
        val result = session.hasMoreQuestions()

        // Then
        assertFalse(result)
    }
    // endregion

    // region canUseLifeline() Tests
    @Test
    fun `canUseLifeline when lifeline available and gamePhase is Playing then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertTrue(result)
    }

    @Test
    fun `canUseLifeline when all three lifelines available and gamePhase is Playing then returns true for all`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When & Then
        assertTrue(session.canUseLifeline(LifelineType.FIFTY_FIFTY))
        assertTrue(session.canUseLifeline(LifelineType.AUDIENCE_POLL))
        assertTrue(session.canUseLifeline(LifelineType.AI_ASSISTANT))
    }

    @Test
    fun `canUseLifeline when lifeline already used then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = partiallyUsedLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when all lifelines used then returns false for all`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = allUsedLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When & Then
        assertFalse(session.canUseLifeline(LifelineType.FIFTY_FIFTY))
        assertFalse(session.canUseLifeline(LifelineType.AUDIENCE_POLL))
        assertFalse(session.canUseLifeline(LifelineType.AI_ASSISTANT))
    }

    @Test
    fun `canUseLifeline when lifeline not available then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = unavailableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when gamePhase is NotStarted then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.NotStarted,
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when gamePhase is Loaded then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Loaded,
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when gamePhase is Answered then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Answered(
                selectedAnswer = "A",
                isCorrect = true,
                revealState = AnswerRevealState.PENDING
            ),
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when gamePhase is GameOver then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.GameOver(finalAmount = 1000L),
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when gamePhase is Victory then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Victory(totalAmount = 1000000L),
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when lifeline not in list then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = listOf(
                LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true)
            ),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }

    @Test
    fun `canUseLifeline when lifelines list is empty then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = emptyList(),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canUseLifeline(LifelineType.FIFTY_FIFTY)

        // Then
        assertFalse(result)
    }
    // endregion

    // region withLifelineUsed() Tests
    @Test
    fun `withLifelineUsed when lifeline available then marks as used`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        // Then
        val fiftyFiftyState = result.availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }
        assertTrue(fiftyFiftyState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when marking one lifeline then others remain unchanged`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        // Then
        val audiencePollState = result.availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }
        val aiAssistantState = result.availableLifelines.find { it.type == LifelineType.AI_ASSISTANT }
        assertFalse(audiencePollState?.isUsed == true)
        assertFalse(aiAssistantState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when using multiple lifelines sequentially then all marked as used`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session
            .withLifelineUsed(LifelineType.FIFTY_FIFTY)
            .withLifelineUsed(LifelineType.AUDIENCE_POLL)
            .withLifelineUsed(LifelineType.AI_ASSISTANT)

        // Then
        result.availableLifelines.forEach { lifeline ->
            assertTrue(lifeline.isUsed)
        }
    }

    @Test
    fun `withLifelineUsed when lifeline already used then remains used`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = partiallyUsedLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        // Then
        val fiftyFiftyState = result.availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }
        assertTrue(fiftyFiftyState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when lifeline not in list then returns unchanged session`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = listOf(
                LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true)
            ),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        // Then
        assertEquals(1, result.availableLifelines.size)
        val audiencePollState = result.availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }
        assertFalse(audiencePollState?.isUsed == true)
    }

    @Test
    fun `withLifelineUsed when called then returns new session instance`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.withLifelineUsed(LifelineType.FIFTY_FIFTY)

        // Then
        assertTrue(session !== result)
    }
    // endregion

    // region withNextQuestion() Tests
    @Test
    fun `withNextQuestion when has more questions then increments index`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            uiOverlay = UIOverlay.MoneyLadder,
            watchAdCount = 0
        )

        // When
        val result = session.withNextQuestion()

        // Then
        assertEquals(1, result.currentQuestionIndex)
    }

    @Test
    fun `withNextQuestion when has more questions then sets gamePhase to Playing`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Answered(
                selectedAnswer = "A",
                isCorrect = true,
                revealState = AnswerRevealState.REVEALED
            ),
            uiOverlay = UIOverlay.MoneyLadder,
            watchAdCount = 0
        )

        // When
        val result = session.withNextQuestion()

        // Then
        assertEquals(GamePhase.Playing, result.gamePhase)
    }

    @Test
    fun `withNextQuestion when has more questions then resets uiOverlay to None`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            uiOverlay = UIOverlay.MoneyLadder,
            watchAdCount = 0
        )

        // When
        val result = session.withNextQuestion()

        // Then
        assertEquals(UIOverlay.None, result.uiOverlay)
    }

    @Test
    fun `withNextQuestion when has more questions then preserves other fields`() {
        // Given
        val session = CurrentGameSession(
            sessionId = "test-session-123",
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = partiallyUsedLifelines,
            moneyEarned = 5000L,
            guaranteedAmount = 1000L,
            gamePhase = GamePhase.Playing,
            uiOverlay = UIOverlay.MoneyLadder,
            watchAdCount = 2
        )

        // When
        val result = session.withNextQuestion()

        // Then
        assertEquals("test-session-123", result.sessionId)
        assertEquals(listOf(mockQuestion1, mockQuestion2, mockQuestion3), result.questions)
        assertEquals(partiallyUsedLifelines, result.availableLifelines)
        assertEquals(5000L, result.moneyEarned)
        assertEquals(1000L, result.guaranteedAmount)
        assertEquals(2, result.watchAdCount)
    }

    @Test
    fun `withNextQuestion when at second to last question then moves to last question`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 1,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.withNextQuestion()

        // Then
        assertEquals(2, result.currentQuestionIndex)
        assertFalse(result.hasMoreQuestions())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `withNextQuestion when at last question then throws exception`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 2,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        session.withNextQuestion()
    }

    @Test(expected = IllegalArgumentException::class)
    fun `withNextQuestion when single question then throws exception`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        session.withNextQuestion()
    }

    @Test(expected = IllegalArgumentException::class)
    fun `withNextQuestion when empty questions list then throws exception`() {
        // Given
        val session = CurrentGameSession.empty()

        // When
        session.withNextQuestion()
    }

    @Test
    fun `withNextQuestion when called then returns new session instance`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.withNextQuestion()

        // Then
        assertTrue(session !== result)
    }
    // endregion

    // region canWalkAway() Tests
    @Test
    fun `canWalkAway when initialized and guaranteedAmount is positive then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 5000L,
            guaranteedAmount = 1000L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canWalkAway()

        // Then
        assertTrue(result)
    }

    @Test
    fun `canWalkAway when initialized and guaranteedAmount is zero then returns false`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 5000L,
            guaranteedAmount = 0L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canWalkAway()

        // Then
        assertFalse(result)
    }

    @Test
    fun `canWalkAway when not initialized and guaranteedAmount is positive then returns false`() {
        // Given
        val session = CurrentGameSession.empty().copy(guaranteedAmount = 1000L)

        // When
        val result = session.canWalkAway()

        // Then
        assertFalse(result)
    }

    @Test
    fun `canWalkAway when not initialized and guaranteedAmount is zero then returns false`() {
        // Given
        val session = CurrentGameSession.empty()

        // When
        val result = session.canWalkAway()

        // Then
        assertFalse(result)
    }

    @Test
    fun `canWalkAway when initialized and guaranteedAmount equals moneyEarned then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 1000L,
            guaranteedAmount = 1000L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canWalkAway()

        // Then
        assertTrue(result)
    }

    @Test
    fun `canWalkAway when initialized and guaranteedAmount greater than moneyEarned then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 500L,
            guaranteedAmount = 1000L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canWalkAway()

        // Then
        assertTrue(result)
    }

    @Test
    fun `canWalkAway when initialized with high guaranteedAmount then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1, mockQuestion2, mockQuestion3),
            currentQuestionIndex = 2,
            availableLifelines = availableLifelines,
            moneyEarned = 32000L,
            guaranteedAmount = 32000L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canWalkAway()

        // Then
        assertTrue(result)
    }

    @Test
    fun `canWalkAway when initialized and guaranteedAmount is one then returns true`() {
        // Given
        val session = CurrentGameSession(
            questions = listOf(mockQuestion1),
            currentQuestionIndex = 0,
            availableLifelines = availableLifelines,
            moneyEarned = 100L,
            guaranteedAmount = 1L,
            gamePhase = GamePhase.Playing,
            watchAdCount = 0
        )

        // When
        val result = session.canWalkAway()

        // Then
        assertTrue(result)
    }
    // endregion
}
