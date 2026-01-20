package com.creative.aiquiz.biz.manage.game

import app.cash.turbine.test
import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.creative.aiquiz.biz.manage.user.UserProfileManager
import com.creative.aiquiz.biz.repo.lifeline.LifelineHelper
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuestionExplanation
import com.creative.aiquiz.biz.repo.question.QuestionRepository
import com.creative.aiquiz.biz.repo.question.QuizData
import com.creative.aiquiz.biz.util.GameConfig
import com.creative.aiquiz.biz.util.GameTimer
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [GameManagerImpl] - tests backward compatibility layer.
 *
 * Created by dan on 06/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameManagerImplTest {

    private lateinit var mockQuestionRepository: QuestionRepository
    private lateinit var mockLifelineHelper: LifelineHelper
    private lateinit var mockUserProfileManager: UserProfileManager
    private lateinit var mockDispatchers: QzDispatchers
    private lateinit var mockGameTimer: GameTimer
    private lateinit var gameManager: GameManagerImpl

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    // Sample test data
    private val sampleExplanation = QuestionExplanation(
        explainForTrueAnswer = "This is correct because...",
        explainForWrongAnswers = mapOf(
            "Option B" to "Wrong because B",
            "Option C" to "Wrong because C",
            "Option D" to "Wrong because D"
        ),
        aiHintMessage = "Consider the facts carefully"
    )

    private fun createQuizData(
        id: Int,
        question: String = "Question $id",
        options: List<String> = listOf("Option A", "Option B", "Option C", "Option D"),
        correctOption: String = "Option A",
        difficulty: QuestionDifficulty = QuestionDifficulty.EASY
    ) = QuizData(
        id = id,
        question = question,
        options = options,
        correctOption = correctOption,
        category = "General",
        explanation = sampleExplanation,
        language = "vi",
        difficulty = difficulty
    )

    private val easyQuestions = (1..5).map { createQuizData(it, difficulty = QuestionDifficulty.EASY) }
    private val mediumQuestions = (6..10).map { createQuizData(it, difficulty = QuestionDifficulty.MEDIUM) }
    private val hardQuestions = (11..15).map { createQuizData(it, difficulty = QuestionDifficulty.HARD) }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        mockQuestionRepository = mockk(relaxed = true)
        mockLifelineHelper = mockk(relaxed = true)
        mockUserProfileManager = mockk(relaxed = true)
        mockGameTimer = mockk(relaxed = true)
        mockDispatchers = object : QzDispatchers {
            override val io = testDispatcher
            override val main = testDispatcher
        }

        // Default mock setup for questions
        coEvery {
            mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any())
        } returns easyQuestions
        coEvery {
            mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any())
        } returns mediumQuestions
        coEvery {
            mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any())
        } returns hardQuestions

        // Create GameManagerImpl directly with all dependencies
        gameManager = GameManagerImpl(
            questionRepository = mockQuestionRepository,
            lifelineHelper = mockLifelineHelper,
            answerProcessor = AnswerProcessor(),
            overlayController = OverlayController(OverlayQueueManager()),
            dispatchers = mockDispatchers,
            gameTimer = mockGameTimer,
            userProfileManager = mockUserProfileManager
        )
    }

    @After
    fun tearDown() {
        clearAllMocks()
        Dispatchers.resetMain()
    }

    // ========== startGame Tests ==========

    @Test
    fun `startGame should reset previous game state before loading new game`() = runTest(testDispatcher) {
        // Given - Complete a game first
        gameManager.startGame()
        advanceUntilIdle()
        repeat(5) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }
        val previousMoney = gameManager.currentSession.first().moneyEarned
        assertTrue("Should have earned money", previousMoney > 0)

        // When - Start a new game
        gameManager.startGame()
        advanceUntilIdle()

        // Then - State should be reset
        val session = gameManager.currentSession.first()
        assertEquals("Money should be reset to 0", 0L, session.moneyEarned)
        assertEquals("Guaranteed should be reset to 0", 0L, session.guaranteedAmount)
        assertEquals("Question index should be 0", 0, session.currentQuestionIndex)
        assertEquals("Phase should be Playing", GamePhase.Playing, session.gamePhase)
        assertEquals("Overlay should be None", UIOverlay.None, session.uiOverlay)
        session.availableLifelines.forEach { lifeline ->
            assertFalse("Lifeline ${lifeline.type} should not be used", lifeline.isUsed)
        }
    }

    @Test
    fun `startGame should load questions and transition to Playing state`() = runTest(testDispatcher) {
        // When
        gameManager.startGame()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("Session should be initialized", session.isInitialized())
        assertEquals("Should have 15 questions", 15, session.questions.size)
        assertEquals("Game phase should be Playing", GamePhase.Playing, session.gamePhase)
        assertEquals("Current question index should be 0", 0, session.currentQuestionIndex)
        // Timer data is now on separate flow
        val timerData = gameManager.timerData.first()
        assertTrue("Timer data should be initialized", timerData.isInitialized())
    }

    @Test
    fun `startGame should initialize all lifelines as available`() = runTest(testDispatcher) {
        // When
        gameManager.startGame()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Should have 3 lifelines", 3, session.availableLifelines.size)
        session.availableLifelines.forEach { lifeline ->
            assertFalse("Lifeline ${lifeline.type} should not be used", lifeline.isUsed)
            assertTrue("Lifeline ${lifeline.type} should be available", lifeline.isAvailable)
        }
    }

    @Test
    fun `startGame should set initial money to zero`() = runTest(testDispatcher) {
        // When
        gameManager.startGame()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Money earned should be 0", 0L, session.moneyEarned)
        assertEquals("Guaranteed amount should be 0", 0L, session.guaranteedAmount)
    }

    @Test
    fun `startGame should start the timer`() = runTest(testDispatcher) {
        // When
        gameManager.startGame()
        advanceUntilIdle()

        // Then
        verify { mockGameTimer.start(GameConfig.Default.timePerQuestion, any(), any()) }
    }

    // ========== Migration Tests - gamePhase and uiOverlay ==========

    @Test
    fun `startGame should set gamePhase to Playing`() = runTest(testDispatcher) {
        // When
        gameManager.startGame()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals(GamePhase.Playing, session.gamePhase)
        assertEquals(UIOverlay.None, session.uiOverlay)
    }

    @Test
    fun `toggleMoneyLadder should set UIOverlay MoneyLadder`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.toggleMoneyLadder(true)
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals(UIOverlay.MoneyLadder, session.uiOverlay)
        assertEquals(GamePhase.Playing, session.gamePhase) // Phase unchanged
    }

    @Test
    fun `submitAnswer should transition to Explanation overlay`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption

        // When - Submit answer (state transitions to Answered during processing)
        gameManager.submitAnswer(correctAnswer)
        advanceUntilIdle()

        // Then - Final state should be Explanation overlay
        val session = gameManager.currentSession.first()
        assertTrue("UIOverlay should be Explanation", session.uiOverlay is UIOverlay.Explanation)
    }

    @Test
    fun `showConfirmWalkAway should set UIOverlay ConfirmWalkAway`() = runTest(testDispatcher) {
        // Given - Need guaranteed money first
        gameManager.startGame()
        advanceUntilIdle()

        // Answer 5 questions to reach safe haven
        repeat(5) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        // When
        gameManager.showConfirmWalkAway()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("UIOverlay should be ConfirmWalkAway", session.uiOverlay is UIOverlay.ConfirmWalkAway)
        val overlay = session.uiOverlay as UIOverlay.ConfirmWalkAway
        assertTrue("Walk away amount should be positive", overlay.amount > 0)
    }

    // ========== submitAnswer Tests - Correct Answer ==========

    @Test
    fun `submitAnswer with correct answer should update money earned`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption

        // When
        gameManager.submitAnswer(correctAnswer)
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Money earned should match first level", 1_000L, session.moneyEarned)
    }

    @Test
    fun `submitAnswer with correct answer should show explanation overlay`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption

        // When
        gameManager.submitAnswer(correctAnswer)
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("Overlay should be Explanation", session.uiOverlay is UIOverlay.Explanation)
        assertTrue("Explanation should be correct", (session.uiOverlay as UIOverlay.Explanation).isCorrect)
    }

    @Test
    fun `submitAnswer with correct answer at safe haven should update guaranteed amount`() = runTest(testDispatcher) {
        // Given - Answer first 4 questions correctly to reach 5th (safe haven)
        gameManager.startGame()
        advanceUntilIdle()

        repeat(4) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        // When - Answer 5th question (safe haven)
        val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
        gameManager.submitAnswer(correctAnswer)
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Guaranteed amount should be 20K (safe haven)", 20_000L, session.guaranteedAmount)
    }

    // ========== submitAnswer Tests - Wrong Answer ==========

    @Test
    fun `submitAnswer with wrong answer should show WatchAdPrompt when ads available`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.submitAnswer("Wrong Answer")
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Overlay should be WatchAdPrompt", UIOverlay.WatchAdPrompt, session.uiOverlay)
    }

    @Test
    fun `submitAnswer with wrong answer should show Explanation when no ads available`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()

        // Use the ad first
        gameManager.submitAnswer("Wrong Answer")
        advanceUntilIdle()
        gameManager.watchAdAndContinue()
        advanceUntilIdle()

        // When - Answer wrong again with no ads
        gameManager.submitAnswer("Another Wrong Answer")
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("Overlay should be Explanation", session.uiOverlay is UIOverlay.Explanation)
        assertFalse("Explanation should be wrong", (session.uiOverlay as UIOverlay.Explanation).isCorrect)
    }

    @Test
    fun `submitAnswer should pause timer`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.submitAnswer("Any Answer")
        advanceUntilIdle()

        // Then
        verify { mockGameTimer.pause() }
    }

    // ========== loadNextQuestion Tests ==========

    @Test
    fun `loadNextQuestion should increment question index`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
        gameManager.submitAnswer(correctAnswer)
        advanceUntilIdle()

        // When
        gameManager.hideAIExplanation() // This calls loadNextQuestion internally
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Question index should be 1", 1, session.currentQuestionIndex)
    }

    @Test
    fun `completing all questions should transition to Victory`() = runTest(testDispatcher) {
        // Given - Answer all 15 questions correctly
        gameManager.startGame()
        advanceUntilIdle()

        repeat(15) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("Phase should be Victory", session.gamePhase is GamePhase.Victory)
        assertEquals("Victory amount should be 1M", 1_000_000L, (session.gamePhase as GamePhase.Victory).totalAmount)
    }

    // ========== Lifeline Tests ==========

    @Test
    fun `useFiftyFifty should mark lifeline as used`() = runTest(testDispatcher) {
        // Given
        coEvery { mockLifelineHelper.applyFiftyFifty(any()) } returns listOf("Option A", "Option B")
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.useFiftyFifty()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        val fiftyFifty = session.availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }
        assertNotNull("50:50 lifeline should exist", fiftyFifty)
        assertTrue("50:50 should be marked as used", fiftyFifty!!.isUsed)
    }

    @Test
    fun `useAudiencePoll should show overlay with poll data`() = runTest(testDispatcher) {
        // Given
        val pollResults = mapOf("Option A" to 0.6f, "Option B" to 0.2f, "Option C" to 0.1f, "Option D" to 0.1f)
        coEvery { mockLifelineHelper.generateAudiencePoll(any()) } returns pollResults
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.useAudiencePoll()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("Overlay should be AudiencePollResults", session.uiOverlay is UIOverlay.AudiencePollResults)
        val overlay = session.uiOverlay as UIOverlay.AudiencePollResults
        assertEquals("Overlay data should match", pollResults, overlay.results)
        val lifeline = session.availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }
        assertTrue("Lifeline should be used", lifeline!!.isUsed)
    }

    @Test
    fun `useAIAssistant should show overlay with AI data`() = runTest(testDispatcher) {
        // Given
        val aiData = AIAssistantData(selectedAnswer = "Option A", hint = "Choose A", confidence = 90)
        coEvery { mockLifelineHelper.generateAIAssistant(any()) } returns aiData
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.useAIAssistant()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("Overlay should be AIAssistantHint", session.uiOverlay is UIOverlay.AIAssistantHint)
        val overlay = session.uiOverlay as UIOverlay.AIAssistantHint
        assertEquals("Overlay selectedAnswer should match", aiData.selectedAnswer, overlay.selectedAnswer)
        assertEquals("Overlay hint should match", aiData.hint, overlay.hint)
        assertEquals("Overlay confidence should match", aiData.confidence, overlay.confidence)
        val lifeline = session.availableLifelines.find { it.type == LifelineType.AI_ASSISTANT }
        assertTrue("Lifeline should be used", lifeline!!.isUsed)
    }


    // ========== Money Ladder Tests ==========

    @Test
    fun `toggleMoneyLadder show should set overlay and pause timer`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.toggleMoneyLadder(true)
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Overlay should be MoneyLadder", UIOverlay.MoneyLadder, session.uiOverlay)
        verify { mockGameTimer.pause() }
    }

    @Test
    fun `toggleMoneyLadder hide should clear overlay and resume timer`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        gameManager.toggleMoneyLadder(true)
        advanceUntilIdle()

        // When
        gameManager.toggleMoneyLadder(false)
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Overlay should be None", UIOverlay.None, session.uiOverlay)
        verify { mockGameTimer.resume() }
    }

    // ========== Walk Away Tests ==========

    @Test
    fun `walkAway should transition to Victory with current money`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        // Earn money at safe haven
        repeat(5) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }
        val moneyBeforeWalk = gameManager.currentSession.first().moneyEarned

        // When
        gameManager.walkAway()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertTrue("Phase should be Victory", session.gamePhase is GamePhase.Victory)
        assertEquals("Victory amount should match", moneyBeforeWalk, (session.gamePhase as GamePhase.Victory).totalAmount)
    }

    @Test
    fun `walkAway should stop timer`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        repeat(5) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        // When
        gameManager.walkAway()
        advanceUntilIdle()

        // Then
        verify { mockGameTimer.stop() }
    }

    // ========== Watch Ad Tests ==========

    @Test
    fun `watchAdAndContinue should decrement ad count and return to Playing`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        val initialAdCount = gameManager.currentSession.first().watchAdCount

        gameManager.submitAnswer("Wrong Answer")
        advanceUntilIdle()

        // When
        gameManager.watchAdAndContinue()
        advanceUntilIdle()

        // Then
        val session = gameManager.currentSession.first()
        assertEquals("Ad count should be decremented", initialAdCount - 1, session.watchAdCount)
        assertEquals("Phase should be Playing", GamePhase.Playing, session.gamePhase)
    }

    // ========== recordGameEnded Tests ==========

    @Test
    fun `recordGameEnded should record correct amount for Victory`() = runTest(testDispatcher) {
        // Given
        coEvery { mockUserProfileManager.addGameStats(any(), any()) } returns Result.success(true)
        gameManager.startGame()
        advanceUntilIdle()

        repeat(6) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        val moneyEarned = gameManager.currentSession.first().moneyEarned
        gameManager.walkAway()
        advanceUntilIdle()

        val expectedQuestions = gameManager.currentSession.first().currentQuestionIndex + 1L

        // When
        gameManager.recordGameEnded()
        advanceUntilIdle()

        // Then
        coVerify { mockUserProfileManager.addGameStats(moneyEarned, expectedQuestions) }
    }

    @Test
    fun `recordGameEnded should record guaranteed amount for GameOver`() = runTest(testDispatcher) {
        // Given
        coEvery { mockUserProfileManager.addGameStats(any(), any()) } returns Result.success(true)
        gameManager.startGame()
        advanceUntilIdle()

        repeat(6) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        val guaranteedAmount = gameManager.currentSession.first().guaranteedAmount

        // Use ad and answer wrong to trigger GameOver
        gameManager.submitAnswer("Wrong Answer")
        advanceUntilIdle()
        gameManager.watchAdAndContinue()
        advanceUntilIdle()
        gameManager.submitAnswer("Wrong Again")
        advanceUntilIdle()
        gameManager.hideAIExplanation()
        advanceUntilIdle()

        assertTrue("Should be in GameOver phase", gameManager.currentSession.first().gamePhase is GamePhase.GameOver)
        val expectedQuestions = gameManager.currentSession.first().currentQuestionIndex + 1L

        // When
        gameManager.recordGameEnded()
        advanceUntilIdle()

        // Then
        coVerify { mockUserProfileManager.addGameStats(guaranteedAmount, expectedQuestions) }
    }

    @Test
    fun `recordGameEnded should use walkAwayAmount during Playing phase`() = runTest(testDispatcher) {
        // Given - Playing phase with money earned but no terminal state
        coEvery { mockUserProfileManager.addGameStats(any(), any()) } returns Result.success(true)
        gameManager.startGame()
        advanceUntilIdle()

        // Answer some questions to earn money
        repeat(6) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        val session = gameManager.currentSession.first()
        assertEquals("Should be in Playing phase", GamePhase.Playing, session.gamePhase)
        val moneyEarned = session.moneyEarned
        val guaranteedAmount = session.guaranteedAmount
        val expectedWalkAway = maxOf(guaranteedAmount, moneyEarned)
        val expectedQuestions = session.currentQuestionIndex + 1L

        // When - Record game ended while still in Playing phase
        gameManager.recordGameEnded()
        advanceUntilIdle()

        // Then - Should use walkAwayAmount (max of guaranteed and earned)
        coVerify { mockUserProfileManager.addGameStats(expectedWalkAway, expectedQuestions) }
    }

    @Test
    fun `recordGameEnded Victory should record moneyEarned directly`() = runTest(testDispatcher) {
        // Given - Complete all 15 questions for full Victory
        coEvery { mockUserProfileManager.addGameStats(any(), any()) } returns Result.success(true)
        gameManager.startGame()
        advanceUntilIdle()

        repeat(15) {
            val correctAnswer = gameManager.currentSession.first().currentQuestion.correctOption
            gameManager.submitAnswer(correctAnswer)
            advanceUntilIdle()
            gameManager.hideAIExplanation()
            advanceUntilIdle()
        }

        val session = gameManager.currentSession.first()
        assertTrue("Should be in Victory phase", session.gamePhase is GamePhase.Victory)
        val moneyEarned = session.moneyEarned
        assertEquals("Should have earned 1M", 1_000_000L, moneyEarned)

        // When
        gameManager.recordGameEnded()
        advanceUntilIdle()

        // Then - Victory uses moneyEarned directly
        coVerify { mockUserProfileManager.addGameStats(1_000_000L, 15L) }
    }

    // ========== Timer Tests ==========

    @Test
    fun `pauseTimer should pause the game timer`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.pauseTimer()
        advanceUntilIdle()

        // Then
        verify { mockGameTimer.pause() }
    }

    @Test
    fun `resumeTimer should resume the game timer`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()
        gameManager.pauseTimer()
        advanceUntilIdle()

        // When
        gameManager.resumeTimer()
        advanceUntilIdle()

        // Then
        verify { mockGameTimer.resume() }
    }

    @Test
    fun `stopTimer should stop the game timer`() = runTest(testDispatcher) {
        // Given
        gameManager.startGame()
        advanceUntilIdle()

        // When
        gameManager.stopTimer()

        // Then
        verify { mockGameTimer.stop() }
    }

    // ========== State Flow Tests ==========

    @Test
    fun `currentSession should emit state updates via Flow`() = runTest(testDispatcher) {
        gameManager.currentSession.test {
            // Initial state
            val initial = awaitItem()
            assertFalse("Initial session should not be initialized", initial.isInitialized())

            // Start game
            gameManager.startGame()
            advanceUntilIdle()

            // Collect updates until Playing phase
            var playingState: CurrentGameSession? = null
            while (playingState?.gamePhase != GamePhase.Playing) {
                playingState = awaitItem()
            }
            assertTrue("Session should be initialized after start", playingState.isInitialized())
            assertEquals("Phase should be Playing", GamePhase.Playing, playingState.gamePhase)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
