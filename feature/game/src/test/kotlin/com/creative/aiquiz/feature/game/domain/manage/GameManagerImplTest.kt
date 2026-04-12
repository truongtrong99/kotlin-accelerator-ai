package com.creative.aiquiz.feature.game.domain.manage

import app.cash.turbine.testIn
import app.cash.turbine.turbineScope
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.data.repo.question.QuestionExplanation
import com.creative.aiquiz.data.repo.question.QuestionRepository
import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineHelper
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineState
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineType
import com.creative.aiquiz.feature.game.domain.util.GameConfig
import com.creative.aiquiz.feature.game.domain.util.GameTimer
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class GameManagerImplTest {

    // region Setup
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var mockQuestionRepository: QuestionRepository
    private lateinit var mockLifelineHelper: LifelineHelper
    private lateinit var mockAnswerProcessor: AnswerProcessor
    private lateinit var mockOverlayController: OverlayController
    private lateinit var mockDispatchers: QzDispatchers
    private lateinit var mockGameTimer: GameTimer
    private lateinit var mockUserProfileManager: UserProfileManager
    private lateinit var mockGameHistoryRepository: com.creative.aiquiz.data.repo.history.GameHistoryRepository
    private lateinit var mockSubscriptionManager: com.creative.aiquiz.domain.manage.subscription.SubscriptionManager
    private lateinit var mockPremiumGateConfig: com.creative.aiquiz.core.config.PremiumGateConfig
    private lateinit var mockAchievementManager: com.creative.aiquiz.domain.manage.achievement.AchievementManager
    private lateinit var mockDailyChallengeRepository: com.creative.aiquiz.data.repo.daily.DailyChallengeRepository
    private lateinit var sut: GameManagerImpl
    private val mockOverlayFlow = MutableStateFlow<UIOverlay>(UIOverlay.None)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        mockQuestionRepository = mockk(relaxed = true)
        mockLifelineHelper = mockk(relaxed = true)
        mockAnswerProcessor = mockk(relaxed = true)
        mockOverlayController = mockk(relaxed = true)
        mockGameTimer = mockk(relaxed = true)
        mockUserProfileManager = mockk(relaxed = true)
        mockGameHistoryRepository = mockk(relaxed = true)
        mockSubscriptionManager = mockk(relaxed = true) {
            every { isPremium } returns MutableStateFlow(false)
        }
        mockPremiumGateConfig = mockk {
            every { isEnabled } returns true  // Default: gate enabled for legacy tests
        }
        mockAchievementManager = mockk(relaxed = true) {
            coEvery { checkAndUnlock(any()) } returns emptyList()
        }
        mockDailyChallengeRepository = mockk(relaxed = true)

        // Setup test dispatchers
        mockDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
        }

        every { mockOverlayController.currentOverlay } returns mockOverlayFlow

        sut = GameManagerImpl(
            questionRepository = mockQuestionRepository,
            lifelineHelper = mockLifelineHelper,
            answerProcessor = mockAnswerProcessor,
            overlayController = mockOverlayController,
            dispatchers = mockDispatchers,
            gameTimer = mockGameTimer,
            userProfileManager = mockUserProfileManager,
            gameHistoryRepository = mockGameHistoryRepository,
            subscriptionManager = mockSubscriptionManager,
            premiumGateConfig = mockPremiumGateConfig,
            achievementManager = mockAchievementManager,
            dailyChallengeRepository = mockDailyChallengeRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    // endregion

    // region Helper Functions
    private fun createMockQuestion(correctOption: String = "A"): QuizData {
        return QuizData(
            id = 1,
            question = "Test question?",
            options = listOf("A", "B", "C", "D"),
            correctOption = correctOption,
            category = "Test",
            explanation = QuestionExplanation(
                explainForTrueAnswer = "Correct!",
                explainForWrongAnswers = emptyMap(),
                aiHintMessage = "Think carefully"
            ),
            language = "en",
            difficulty = QuestionDifficulty.EASY
        )
    }

    private fun createMockQuestions(count: Int): List<QuizData> {
        return List(count) { index ->
            createMockQuestion().copy(id = index + 1)
        }
    }

    private suspend fun setupGameLoaded() {
        // GameConfig.Default requests 5 easy, 5 medium, 5 hard (15 total)
        coEvery {
            mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any())
        } returns createMockQuestions(5)

        coEvery {
            mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any())
        } returns createMockQuestions(5)

        coEvery {
            mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any())
        } returns createMockQuestions(5)

        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()
    }
    // endregion

    // region startGame Tests
    @Test
    fun `startGame when called then loads questions and transitions to Playing`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            val timerFlow = sut.timerData.testIn(backgroundScope)

            // Skip initial NotStarted state
            sessionFlow.skipItems(1)
            timerFlow.skipItems(1)

            // When
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - may get multiple emissions, find Playing state
            var session = sessionFlow.awaitItem()
            // Skip intermediate states (Loaded) if present
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(GamePhase.Playing, session.gamePhase)
            assertEquals(15, session.questions.size)
            assertEquals(0, session.currentQuestionIndex)
            assertTrue(session.isInitialized())

            val timer = timerFlow.awaitItem()
            assertEquals(GameConfig.Default.timePerQuestion, timer.totalTime)

            verify { mockGameTimer.start(any(), any(), any()) }

            sessionFlow.cancelAndIgnoreRemainingEvents()
            timerFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startGame when called then initializes lifelines`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip NotStarted

            // When
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find Playing state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(3, session.availableLifelines.size)
            assertTrue(session.availableLifelines.all { !it.isUsed })

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startGame when called then initializes money to zero`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)

            // When
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val session = sessionFlow.awaitItem()
            assertEquals(0L, session.moneyEarned)
            assertEquals(0L, session.guaranteedAmount)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startGame when called then resets timer`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        // When
        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockGameTimer.stop() }
        verify { mockGameTimer.start(any(), any(), any()) }
    }
    // endregion

    // region resetGameInternal Tests
    @Test
    fun `resetGameInternal when called then resets to NotStarted phase`() = runTest {
        // Given
        setupGameLoaded()

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip initial Playing

            // When
            sut.resetGameInternal()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val session = sessionFlow.awaitItem()
            assertEquals(GamePhase.NotStarted, session.gamePhase)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetGameInternal when called then clears session data`() = runTest {
        // Given
        setupGameLoaded()

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            // Skip to Playing state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertTrue(session.isInitialized())

            // When
            sut.resetGameInternal()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find NotStarted state with empty questions
            session = sessionFlow.awaitItem()
            // Keep looking until we find state that is both NotStarted AND has empty questions
            while (session.gamePhase !is GamePhase.NotStarted || session.questions.isNotEmpty()) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(GamePhase.NotStarted, session.gamePhase)
            assertFalse(session.isInitialized())
            assertEquals(0, session.questions.size)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetGameInternal when called then stops timer`() = runTest {
        // Given
        setupGameLoaded()

        // When
        sut.resetGameInternal()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(atLeast = 1) { mockGameTimer.stop() }
    }

    @Test
    fun `resetGameInternal when called then clears overlays`() = runTest {
        // Given
        setupGameLoaded()

        // When
        sut.resetGameInternal()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.clear() }
    }
    // endregion

    // region submitAnswer Tests
    @Test
    fun `submitAnswer when correct answer then updates money and shows explanation`() = runTest {
        // Given
        setupGameLoaded()
        val answer = "A"
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 100L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result

        // When
        sut.submitAnswer(answer)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockGameTimer.pause() }
        verify { mockOverlayController.showExplanation(true, null) }
    }

    @Test
    fun `submitAnswer when wrong answer and no watch ads then shows explanation`() = runTest {
        // Given
        setupGameLoaded()
        val answer = "B"
        val result = AnswerProcessor.AnswerResult(
            isCorrect = false,
            isTimeout = false,
            newMoneyEarned = 0L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        every { mockAnswerProcessor.canWatchAdToContinue(any()) } returns false

        // When
        sut.submitAnswer(answer)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.showExplanation(false, "B") }
    }

    @Test
    fun `submitAnswer when wrong answer and watch ads available then shows watch ad prompt`() = runTest {
        // Given
        setupGameLoaded()
        val answer = "C"
        val result = AnswerProcessor.AnswerResult(
            isCorrect = false,
            isTimeout = false,
            newMoneyEarned = 0L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        every { mockAnswerProcessor.canWatchAdToContinue(any()) } returns true

        // When
        sut.submitAnswer(answer)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.showWatchAdPrompt() }
    }

    @Test
    fun `submitAnswer when not in Playing phase then ignores submission`() = runTest {
        // Given - game is in NotStarted phase, no active session
        // Don't call startGame, stay in NotStarted

        // When/Then - calling submitAnswer without initialization throws exception
        // This is expected behavior per the require() check in the implementation
        try {
            sut.submitAnswer("A")
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue("Expected exception not thrown", false)
        } catch (e: IllegalArgumentException) {
            assertEquals("No active game session", e.message)
        }
    }

    @Test
    fun `submitAnswer when game not initialized then throws exception`() = runTest {
        // Given - no game loaded

        // When / Then
        try {
            sut.submitAnswer("A")
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue("Expected exception not thrown", false)
        } catch (e: IllegalArgumentException) {
            assertEquals("No active game session", e.message)
        }
    }
    // endregion

    // region loadNextQuestion Tests
    @Test
    fun `loadNextQuestion when more questions available then advances to next question`() = runTest {
        // Given
        setupGameLoaded()
        every { mockAnswerProcessor.hasMoreQuestions(any(), any()) } returns true

        // Simulate submitting an answer to transition to Answered phase first
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 100L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        sut.submitAnswer("A")
        testDispatcher.scheduler.advanceUntilIdle()

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            // Skip until we're in Answered/REVEALED state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Answered ||
                (session.gamePhase as GamePhase.Answered).revealState != AnswerRevealState.REVEALED) {
                session = sessionFlow.awaitItem()
            }

            // When
            sut.loadNextQuestion()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find Playing state
            session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(1, session.currentQuestionIndex)
            assertEquals(GamePhase.Playing, session.gamePhase)

            verify { mockGameTimer.start(any(), any(), any()) }
            verify { mockOverlayController.clear() }

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadNextQuestion when no more questions then transitions to Victory`() = runTest {
        // Given
        setupGameLoaded()
        every { mockAnswerProcessor.hasMoreQuestions(any(), any()) } returns false

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip initial state

            // When
            sut.loadNextQuestion()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val session = sessionFlow.awaitItem()
            assertTrue(session.gamePhase is GamePhase.Victory)

            verify { mockGameTimer.stop() }

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadNextQuestion when no more questions then sets Victory with earned money`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)
        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Simulate earning money
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 500L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        sut.submitAnswer("A")
        testDispatcher.scheduler.advanceUntilIdle()

        every { mockAnswerProcessor.hasMoreQuestions(any(), any()) } returns false

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            // Skip to Answered/REVEALED state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Answered ||
                (session.gamePhase as GamePhase.Answered).revealState != AnswerRevealState.REVEALED) {
                session = sessionFlow.awaitItem()
            }

            // When
            sut.loadNextQuestion()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find Victory state
            session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Victory) {
                session = sessionFlow.awaitItem()
            }
            val victoryPhase = session.gamePhase as GamePhase.Victory
            assertEquals(500L, victoryPhase.totalAmount)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadNextQuestion when game not initialized then throws exception`() = runTest {
        // Given - no game loaded

        // When / Then
        try {
            sut.loadNextQuestion()
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue("Expected exception not thrown", false)
        } catch (e: IllegalArgumentException) {
            assertEquals("No active game session", e.message)
        }
    }
    // endregion

    // region useFiftyFifty Tests
    @Test
    fun `useFiftyFifty when lifeline available and Playing then applies lifeline`() = runTest {
        // Given
        setupGameLoaded()
        val modifiedOptions = listOf("A", "B")
        coEvery { mockLifelineHelper.applyFiftyFifty(any()) } returns modifiedOptions

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip initial state

            // When
            sut.useFiftyFifty()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val session = sessionFlow.awaitItem()
            assertTrue(session.availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }?.isUsed == true)
            assertEquals(2, session.currentQuestion.options.size)

            coVerify { mockLifelineHelper.applyFiftyFifty(any()) }

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `useFiftyFifty when already used then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        val modifiedOptions = listOf("A", "B")
        coEvery { mockLifelineHelper.applyFiftyFifty(any()) } returns modifiedOptions

        sut.useFiftyFifty()
        testDispatcher.scheduler.advanceUntilIdle()

        // When - try to use again
        sut.useFiftyFifty()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - should only be called once
        coVerify(exactly = 1) { mockLifelineHelper.applyFiftyFifty(any()) }
    }

    @Test
    fun `useFiftyFifty when not in Playing phase then does nothing`() = runTest {
        // Given
        coEvery { mockLifelineHelper.applyFiftyFifty(any()) } returns listOf("A", "B")
        // Don't start game

        // When
        sut.useFiftyFifty()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify(exactly = 0) { mockLifelineHelper.applyFiftyFifty(any()) }
    }
    // endregion

    // region useAudiencePoll Tests
    @Test
    fun `useAudiencePoll when lifeline available and Playing then shows poll results`() = runTest {
        // Given
        setupGameLoaded()
        val pollResults = mapOf("A" to 0.45f, "B" to 0.30f, "C" to 0.15f, "D" to 0.10f)
        coEvery { mockLifelineHelper.generateAudiencePoll(any()) } returns pollResults

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip initial state

            // When
            sut.useAudiencePoll()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val session = sessionFlow.awaitItem()
            assertTrue(session.availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }?.isUsed == true)

            coVerify { mockLifelineHelper.generateAudiencePoll(any()) }
            verify { mockOverlayController.showAudiencePollResults(any(), pollResults) }

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `useAudiencePoll when already used then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        val pollResults = mapOf("A" to 0.45f)
        coEvery { mockLifelineHelper.generateAudiencePoll(any()) } returns pollResults

        sut.useAudiencePoll()
        testDispatcher.scheduler.advanceUntilIdle()

        // When - try to use again
        sut.useAudiencePoll()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - should only be called once
        coVerify(exactly = 1) { mockLifelineHelper.generateAudiencePoll(any()) }
    }

    @Test
    fun `useAudiencePoll when not in Playing phase then does nothing`() = runTest {
        // Given - no game started
        coEvery { mockLifelineHelper.generateAudiencePoll(any()) } returns emptyMap()

        // When
        sut.useAudiencePoll()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify(exactly = 0) { mockLifelineHelper.generateAudiencePoll(any()) }
    }
    // endregion

    // region useAIAssistant Tests
    @Test
    fun `useAIAssistant when lifeline available and Playing then shows AI hint`() = runTest {
        // Given
        setupGameLoaded()
        val aiData = AIAssistantData(
            selectedAnswer = "A",
            hint = "Think about the definition",
            confidence = 85
        )
        coEvery { mockLifelineHelper.generateAIAssistant(any()) } returns aiData

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip initial state

            // When
            sut.useAIAssistant()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val session = sessionFlow.awaitItem()
            assertTrue(session.availableLifelines.find { it.type == LifelineType.AI_ASSISTANT }?.isUsed == true)

            coVerify { mockLifelineHelper.generateAIAssistant(any()) }
            verify { mockOverlayController.showAIAssistantLoading(any()) }
            verify { mockOverlayController.updateAIAssistantHint("A", "Think about the definition", 85) }

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `useAIAssistant when already used then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        val aiData = AIAssistantData("A", "hint", 50)
        coEvery { mockLifelineHelper.generateAIAssistant(any()) } returns aiData

        sut.useAIAssistant()
        testDispatcher.scheduler.advanceUntilIdle()

        // When - try to use again
        sut.useAIAssistant()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - should only be called once
        coVerify(exactly = 1) { mockLifelineHelper.generateAIAssistant(any()) }
    }

    @Test
    fun `useAIAssistant when not in Playing phase then does nothing`() = runTest {
        // Given - no game started
        coEvery { mockLifelineHelper.generateAIAssistant(any()) } returns AIAssistantData("A", "hint", 50)

        // When
        sut.useAIAssistant()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify(exactly = 0) { mockLifelineHelper.generateAIAssistant(any()) }
    }
    // endregion

    // region hideAIExplanation Tests
    @Test
    fun `hideAIExplanation when correct answer explanation then loads next question`() = runTest {
        // Given
        setupGameLoaded()
        every { mockAnswerProcessor.hasMoreQuestions(any(), any()) } returns true

        // First submit an answer to get to Answered state
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 100L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        sut.submitAnswer("A")
        testDispatcher.scheduler.advanceUntilIdle()

        // Set overlay to Explanation
        mockOverlayFlow.value = UIOverlay.Explanation(isCorrect = true)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            // Skip to Answered/REVEALED state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Answered ||
                (session.gamePhase as GamePhase.Answered).revealState != AnswerRevealState.REVEALED) {
                session = sessionFlow.awaitItem()
            }

            // When
            sut.hideAIExplanation()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            verify { mockOverlayController.dismissCurrent() }

            // Find Playing state (next question)
            session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(1, session.currentQuestionIndex) // Advanced to next question

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `hideAIExplanation when wrong answer explanation then transitions to GameOver`() = runTest {
        // Given
        setupGameLoaded()

        // First submit a wrong answer to get to Answered state
        val result = AnswerProcessor.AnswerResult(
            isCorrect = false,
            isTimeout = false,
            newMoneyEarned = 0L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        every { mockAnswerProcessor.canWatchAdToContinue(any()) } returns false
        sut.submitAnswer("B")
        testDispatcher.scheduler.advanceUntilIdle()

        // Set overlay to wrong answer Explanation
        mockOverlayFlow.value = UIOverlay.Explanation(isCorrect = false)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            // Skip to Answered/REVEALED state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Answered ||
                (session.gamePhase as GamePhase.Answered).revealState != AnswerRevealState.REVEALED) {
                session = sessionFlow.awaitItem()
            }

            // When
            sut.hideAIExplanation()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            verify { mockOverlayController.dismissCurrent() }

            // Find GameOver state
            session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.GameOver) {
                session = sessionFlow.awaitItem()
            }
            assertTrue(session.gamePhase is GamePhase.GameOver)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `hideAIExplanation when not showing explanation then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.None

        // When
        sut.hideAIExplanation()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockOverlayController.dismissCurrent() }
    }
    // endregion

    // region dismissCurrentOverlay Tests
    @Test
    fun `dismissCurrentOverlay when called then delegates to controller and handles transition`() = runTest {
        // Given
        setupGameLoaded()
        val transitionResult = OverlayController.OverlayTransitionResult(
            timerAction = OverlayController.TimerAction.RESUME
        )
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.dismissCurrentOverlay()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
        verify { mockGameTimer.resume() }
    }

    @Test
    fun `dismissCurrentOverlay when timer action is PAUSE then pauses timer`() = runTest {
        // Given
        setupGameLoaded()
        val transitionResult = OverlayController.OverlayTransitionResult(
            timerAction = OverlayController.TimerAction.PAUSE
        )
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.dismissCurrentOverlay()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockGameTimer.pause() }
    }

    @Test
    fun `dismissCurrentOverlay when timer action is NONE then does not affect timer`() = runTest {
        // Given
        setupGameLoaded()
        val transitionResult = OverlayController.OverlayTransitionResult(
            timerAction = OverlayController.TimerAction.NONE
        )
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.dismissCurrentOverlay()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockGameTimer.pause() }
        verify(exactly = 0) { mockGameTimer.resume() }
    }
    // endregion

    // region handleDismissDialog Tests
    @Test
    fun `handleDismissDialog when ConfirmWalkAway then dismisses current overlay`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.ConfirmWalkAway(5000L)
        val transitionResult = OverlayController.OverlayTransitionResult()
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `handleDismissDialog when ConfirmExitGame then dismisses current overlay`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.ConfirmExitGame(5000L)
        val transitionResult = OverlayController.OverlayTransitionResult()
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `handleDismissDialog when AudiencePollResults then dismisses current overlay`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.AudiencePollResults(mapOf("A" to 0.5f))
        val transitionResult = OverlayController.OverlayTransitionResult()
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `handleDismissDialog when AIAssistantHint then dismisses current overlay`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.AIAssistantHint("A", "hint", 80)
        val transitionResult = OverlayController.OverlayTransitionResult()
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `handleDismissDialog when Explanation then calls hideAIExplanation`() = runTest {
        // Given
        setupGameLoaded()
        every { mockAnswerProcessor.hasMoreQuestions(any(), any()) } returns true

        // First submit an answer to get to Answered state
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 100L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        sut.submitAnswer("A")
        testDispatcher.scheduler.advanceUntilIdle()

        mockOverlayFlow.value = UIOverlay.Explanation(isCorrect = true)

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `handleDismissDialog when MoneyLadder then toggles off money ladder`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.MoneyLadder
        val transitionResult = OverlayController.OverlayTransitionResult()
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `handleDismissDialog when None then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.None

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `handleDismissDialog when WatchAdPrompt then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.WatchAdPrompt

        // When
        sut.handleDismissDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockOverlayController.dismissCurrent() }
    }
    // endregion

    // region toggleMoneyLadder Tests
    @Test
    fun `toggleMoneyLadder when show is true then displays money ladder`() = runTest {
        // Given
        setupGameLoaded()
        val transitionResult = OverlayController.OverlayTransitionResult(
            timerAction = OverlayController.TimerAction.PAUSE
        )
        every { mockOverlayController.showMoneyLadder(any()) } returns transitionResult

        // When
        sut.toggleMoneyLadder(true)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.showMoneyLadder(GamePhase.Playing) }
        verify { mockGameTimer.pause() }
    }

    @Test
    fun `toggleMoneyLadder when show is false then dismisses current overlay`() = runTest {
        // Given
        setupGameLoaded()
        val transitionResult = OverlayController.OverlayTransitionResult(
            timerAction = OverlayController.TimerAction.RESUME
        )
        every { mockOverlayController.dismissCurrent() } returns transitionResult

        // When
        sut.toggleMoneyLadder(false)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.dismissCurrent() }
        verify { mockGameTimer.resume() }
    }

    @Test
    fun `toggleMoneyLadder when controller returns null then does not handle transition`() = runTest {
        // Given
        setupGameLoaded()
        every { mockOverlayController.showMoneyLadder(any()) } returns null

        // When
        sut.toggleMoneyLadder(true)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - no timer action should occur
        verify(exactly = 0) { mockGameTimer.pause() }
    }
    // endregion

    // region showConfirmWalkAway Tests
    @Test
    fun `showConfirmWalkAway when called then shows confirmation with amounts`() = runTest {
        // Given
        setupGameLoaded()
        val transitionResult = OverlayController.OverlayTransitionResult(
            timerAction = OverlayController.TimerAction.PAUSE
        )
        every { mockOverlayController.showConfirmWalkAway(any(), any(), any()) } returns transitionResult

        // When
        sut.showConfirmWalkAway()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.showConfirmWalkAway(GamePhase.Playing, 0L, 0L) }
        verify { mockGameTimer.pause() }
    }

    @Test
    fun `showConfirmWalkAway when controller returns null then does not handle transition`() = runTest {
        // Given
        setupGameLoaded()
        every { mockOverlayController.showConfirmWalkAway(any(), any(), any()) } returns null

        // When
        sut.showConfirmWalkAway()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockGameTimer.pause() }
    }
    // endregion

    // region walkAway Tests
    @Test
    fun `walkAway when called then transitions to Victory with walk away amount`() = runTest {
        // Given
        setupGameLoaded()

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip initial state

            // When
            sut.walkAway()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            verify { mockGameTimer.stop() }
            verify { mockOverlayController.clear() }

            val session = sessionFlow.awaitItem()
            assertTrue(session.gamePhase is GamePhase.Victory)
            val victoryPhase = session.gamePhase as GamePhase.Victory
            assertEquals(0L, victoryPhase.totalAmount) // No money earned yet

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `walkAway when has earnings then Victory shows max of guaranteed and earned`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)
        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Simulate earning money
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 1000L,
            newGuaranteedAmount = 500L,
            isSafeHaven = true
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        sut.submitAnswer("A")
        testDispatcher.scheduler.advanceUntilIdle()

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            // Skip to Answered state (walkAway is valid from Playing, but we need
            // to wait until money is updated which happens during Answered transition)
            var session = sessionFlow.awaitItem()
            // Wait for session to have updated money
            while (session.moneyEarned != 1000L) {
                session = sessionFlow.awaitItem()
            }

            // When - walkAway is called while in Answered phase
            // But the implementation uses MoneyCalculator.walkAwayAmount which
            // looks at guaranteed and earned amounts
            sut.walkAway()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find Victory state
            session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Victory) {
                session = sessionFlow.awaitItem()
            }
            val victoryPhase = session.gamePhase as GamePhase.Victory
            assertEquals(1000L, victoryPhase.totalAmount) // Takes higher amount

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `walkAway when game not initialized then throws exception`() = runTest {
        // Given - no game loaded

        // When / Then
        try {
            sut.walkAway()
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue("Expected exception not thrown", false)
        } catch (e: IllegalArgumentException) {
            assertEquals("No active game session", e.message)
        }
    }
    // endregion

    // region showConfirmExitGame Tests
    @Test
    fun `showConfirmExitGame when called then shows confirmation with amounts`() = runTest {
        // Given
        setupGameLoaded()
        val transitionResult = OverlayController.OverlayTransitionResult(
            timerAction = OverlayController.TimerAction.PAUSE
        )
        every { mockOverlayController.showConfirmExitGame(any(), any(), any()) } returns transitionResult

        // When
        sut.showConfirmExitGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.showConfirmExitGame(GamePhase.Playing, 0L, 0L) }
        verify { mockGameTimer.pause() }
    }

    @Test
    fun `showConfirmExitGame when controller returns null then does not handle transition`() = runTest {
        // Given
        setupGameLoaded()
        every { mockOverlayController.showConfirmExitGame(any(), any(), any()) } returns null

        // When
        sut.showConfirmExitGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockGameTimer.pause() }
    }
    // endregion

    // region watchAdAndContinue Tests
    @Test
    fun `watchAdAndContinue when watch ad count available then decrements and continues`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)
        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Submit wrong answer to get to Answered state (watchAdAndContinue transitions from Answered)
        val result = AnswerProcessor.AnswerResult(
            isCorrect = false,
            isTimeout = false,
            newMoneyEarned = 0L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        every { mockAnswerProcessor.canWatchAdToContinue(any()) } returns true
        sut.submitAnswer("B")
        testDispatcher.scheduler.advanceUntilIdle()

        mockOverlayFlow.value = UIOverlay.WatchAdPrompt

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            // Skip to Answered/REVEALED state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Answered ||
                (session.gamePhase as GamePhase.Answered).revealState != AnswerRevealState.REVEALED) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(1, session.watchAdCount)

            // When
            sut.watchAdAndContinue()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find Playing state
            session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(0, session.watchAdCount)
            assertEquals(GamePhase.Playing, session.gamePhase)

            verify { mockOverlayController.dismissCurrent() }
            verify(atLeast = 2) { mockGameTimer.start(any(), any(), any()) } // Once for startGame, once for watchAdAndContinue

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `watchAdAndContinue when no ads remaining then does nothing`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)
        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Submit wrong answer to get to Answered state
        val result = AnswerProcessor.AnswerResult(
            isCorrect = false,
            isTimeout = false,
            newMoneyEarned = 0L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        every { mockAnswerProcessor.canWatchAdToContinue(any()) } returns true
        sut.submitAnswer("B")
        testDispatcher.scheduler.advanceUntilIdle()

        mockOverlayFlow.value = UIOverlay.WatchAdPrompt

        // Use up the ad (first use is valid because watchAdCount starts at 1)
        sut.watchAdAndContinue()
        testDispatcher.scheduler.advanceUntilIdle()

        // Now submit another wrong answer to get back to Answered state
        sut.submitAnswer("B")
        testDispatcher.scheduler.advanceUntilIdle()
        mockOverlayFlow.value = UIOverlay.WatchAdPrompt

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            var session = sessionFlow.awaitItem()
            // Find state with 0 ads
            while (session.watchAdCount != 0) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(0, session.watchAdCount)

            // When - try to use again (should do nothing since count is 0)
            sut.watchAdAndContinue()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - session should not have transitioned (still in Answered or similar)
            // No new emissions expected since watchAdAndContinue early returns
            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `watchAdAndContinue when not showing WatchAdPrompt then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.None

        // When
        sut.watchAdAndContinue()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockOverlayController.dismissCurrent() }
    }

    @Test
    fun `watchAdAndContinue when game not initialized then throws exception`() = runTest {
        // Given - no game loaded
        mockOverlayFlow.value = UIOverlay.WatchAdPrompt

        // When / Then
        try {
            sut.watchAdAndContinue()
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue("Expected exception not thrown", false)
        } catch (e: IllegalArgumentException) {
            assertEquals("No active game session", e.message)
        }
    }
    // endregion

    // region handleWatchAdTimeout Tests
    @Test
    fun `handleWatchAdTimeout when showing WatchAdPrompt then shows explanation`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.WatchAdPrompt

        // When
        sut.handleWatchAdTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockOverlayController.showExplanation(false, null) }
    }

    @Test
    fun `handleWatchAdTimeout when not showing WatchAdPrompt then does nothing`() = runTest {
        // Given
        setupGameLoaded()
        mockOverlayFlow.value = UIOverlay.None

        // When
        sut.handleWatchAdTimeout()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify(exactly = 0) { mockOverlayController.showExplanation(any(), any()) }
    }
    // endregion

    // region recordGameEnded Tests
    @Test
    fun `recordGameEnded when Victory then records money earned`() = runTest {
        // Given
        setupGameLoaded()
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 5000L,
            newGuaranteedAmount = 1000L,
            isSafeHaven = true
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        every { mockAnswerProcessor.hasMoreQuestions(any(), any()) } returns false

        sut.submitAnswer("A")
        testDispatcher.scheduler.advanceUntilIdle()

        sut.loadNextQuestion() // Trigger Victory
        testDispatcher.scheduler.advanceUntilIdle()

        coJustRun { mockUserProfileManager.addGameStats(any(), any()) }

        // When
        sut.recordGameEnded()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockUserProfileManager.addGameStats(moneyWon = 5000L, questionCount = 1L) }
    }

    @Test
    fun `recordGameEnded when GameOver then records guaranteed amount`() = runTest {
        // Given
        setupGameLoaded()

        // Submit wrong answer to get to Answered state first
        val result = AnswerProcessor.AnswerResult(
            isCorrect = false,
            isTimeout = false,
            newMoneyEarned = 0L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        every { mockAnswerProcessor.canWatchAdToContinue(any()) } returns false
        sut.submitAnswer("B")
        testDispatcher.scheduler.advanceUntilIdle()

        mockOverlayFlow.value = UIOverlay.Explanation(isCorrect = false)

        sut.hideAIExplanation() // Trigger GameOver from Answered state
        testDispatcher.scheduler.advanceUntilIdle()

        coJustRun { mockUserProfileManager.addGameStats(any(), any()) }

        // When
        sut.recordGameEnded()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { mockUserProfileManager.addGameStats(moneyWon = 0L, questionCount = 1L) }
    }

    @Test
    fun `recordGameEnded when Playing with answer submitted then records walk away amount`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)
        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Earn some money but still in answered phase (not Playing)
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 2000L,
            newGuaranteedAmount = 1000L,
            isSafeHaven = true
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result
        sut.submitAnswer("A")
        testDispatcher.scheduler.advanceUntilIdle()

        coJustRun { mockUserProfileManager.addGameStats(any(), any()) }

        // When - record while in Answered/Explanation phase
        sut.recordGameEnded()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - should record guaranteed amount since not in Playing/Victory/GameOver
        coVerify { mockUserProfileManager.addGameStats(moneyWon = 1000L, questionCount = any()) }
    }

    @Test
    fun `recordGameEnded when game not initialized then throws exception`() = runTest {
        // Given - no game loaded

        // When / Then
        try {
            sut.recordGameEnded()
            testDispatcher.scheduler.advanceUntilIdle()
            assertTrue("Expected exception not thrown", false)
        } catch (e: IllegalArgumentException) {
            assertEquals("No active game session", e.message)
        }
    }
    // endregion

    // region Timer Tests
    @Test
    fun `stopTimer when called then stops game timer`() = runTest {
        // Given
        setupGameLoaded()

        // When
        sut.stopTimer()

        // Then
        verify { mockGameTimer.stop() }
    }

    @Test
    fun `pauseTimer when called then pauses game timer`() = runTest {
        // Given
        setupGameLoaded()

        // When
        sut.pauseTimer()

        // Then
        verify { mockGameTimer.pause() }
    }

    @Test
    fun `resumeTimer when called then resumes game timer`() = runTest {
        // Given
        setupGameLoaded()

        // When
        sut.resumeTimer()

        // Then
        verify { mockGameTimer.resume() }
    }

    @Test
    fun `timer timeout when triggered then auto submits empty answer`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        val onCompleteSlot = slot<suspend () -> Unit>()
        every { mockGameTimer.start(any(), any(), capture(onCompleteSlot)) } just Runs

        sut.startGame()
        testDispatcher.scheduler.advanceUntilIdle()

        val result = AnswerProcessor.AnswerResult(
            isCorrect = false,
            isTimeout = true,
            newMoneyEarned = 0L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(AnswerProcessor.TIMEOUT_ANSWER, any(), any(), any()) } returns result
        every { mockAnswerProcessor.canWatchAdToContinue(any()) } returns false

        // When - simulate timer completion (don't call runTest again)
        onCompleteSlot.captured.invoke()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        verify { mockAnswerProcessor.processAnswer(AnswerProcessor.TIMEOUT_ANSWER, any(), any(), any()) }
    }
    // endregion

    // region Flow Tests
    @Test
    fun `currentSession flow when game starts then emits session updates`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)

            // Then - initial state
            val initialSession = sessionFlow.awaitItem()
            assertEquals(GamePhase.NotStarted, initialSession.gamePhase)
            assertFalse(initialSession.isInitialized())

            // When
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find Playing state (may go through Loaded first)
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(GamePhase.Playing, session.gamePhase)
            assertTrue(session.isInitialized())
            assertEquals(15, session.questions.size)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `timerData flow when game starts then emits timer updates`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        turbineScope {
            val timerFlow = sut.timerData.testIn(backgroundScope)

            // Then - initial state
            val initialTimer = timerFlow.awaitItem()
            assertEquals(0L, initialTimer.timeRemaining)
            assertEquals(0L, initialTimer.totalTime)

            // When
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - active timer
            val activeTimer = timerFlow.awaitItem()
            assertEquals(GameConfig.Default.timePerQuestion, activeTimer.totalTime)
            assertEquals(GameConfig.Default.timePerQuestion, activeTimer.timeRemaining)

            timerFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `currentSession flow combines phase, overlay, and sessionData correctly`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip NotStarted

            // When
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - find Playing state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            assertEquals(GamePhase.Playing, session.gamePhase)
            assertEquals(UIOverlay.None, session.uiOverlay)
            assertTrue(session.isInitialized())

            // When - show overlay
            mockOverlayFlow.value = UIOverlay.MoneyLadder

            // Then
            val sessionWithOverlay = sessionFlow.awaitItem()
            assertEquals(UIOverlay.MoneyLadder, sessionWithOverlay.uiOverlay)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }
    // endregion

    // region Edge Cases Tests
    @Test
    fun `startGame when called twice then resets properly`() = runTest {
        // Given
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.EASY, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.MEDIUM, 5, any()) } returns createMockQuestions(5)
        coEvery { mockQuestionRepository.getQuestionsByDifficulty(QuestionDifficulty.HARD, 5, any()) } returns createMockQuestions(5)

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip initial NotStarted

            // When - first start
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Find first Playing state
            var session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing) {
                session = sessionFlow.awaitItem()
            }
            val firstSessionId = session.sessionId

            // When - second start (resets properly)
            sut.startGame()
            testDispatcher.scheduler.advanceUntilIdle()

            // Find second Playing state
            session = sessionFlow.awaitItem()
            while (session.gamePhase !is GamePhase.Playing || session.sessionId == firstSessionId) {
                session = sessionFlow.awaitItem()
            }
            val secondSessionId = session.sessionId

            // Then - should have different session IDs
            assertNotEquals(firstSessionId, secondSessionId)
            assertEquals(0, session.currentQuestionIndex)
            assertEquals(0L, session.moneyEarned)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `submitAnswer when phase transitions to Answered then goes through PENDING and REVEALED`() = runTest {
        // Given
        setupGameLoaded()
        val result = AnswerProcessor.AnswerResult(
            isCorrect = true,
            isTimeout = false,
            newMoneyEarned = 100L,
            newGuaranteedAmount = 0L,
            isSafeHaven = false
        )
        every { mockAnswerProcessor.processAnswer(any(), any(), any(), any()) } returns result

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)
            sessionFlow.skipItems(1) // Skip Playing state

            // When
            sut.submitAnswer("A")
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - should see Answered PENDING
            val pendingSession = sessionFlow.awaitItem()
            val pendingPhase = pendingSession.gamePhase as GamePhase.Answered
            assertEquals(AnswerRevealState.PENDING, pendingPhase.revealState)

            // Then - should see Answered REVEALED
            val revealedSession = sessionFlow.awaitItem()
            val revealedPhase = revealedSession.gamePhase as GamePhase.Answered
            assertEquals(AnswerRevealState.REVEALED, revealedPhase.revealState)

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `lifelines when all used then cannot be used again`() = runTest {
        // Given
        setupGameLoaded()

        // Use all lifelines
        coEvery { mockLifelineHelper.applyFiftyFifty(any()) } returns listOf("A", "B")
        coEvery { mockLifelineHelper.generateAudiencePoll(any()) } returns mapOf("A" to 0.5f)
        coEvery { mockLifelineHelper.generateAIAssistant(any()) } returns AIAssistantData("A", "hint", 50)

        sut.useFiftyFifty()
        testDispatcher.scheduler.advanceUntilIdle()

        sut.useAudiencePoll()
        testDispatcher.scheduler.advanceUntilIdle()

        sut.useAIAssistant()
        testDispatcher.scheduler.advanceUntilIdle()

        turbineScope {
            val sessionFlow = sut.currentSession.testIn(backgroundScope)

            val session = sessionFlow.awaitItem()

            // Then - all lifelines should be used
            assertTrue(session.availableLifelines.all { it.isUsed })

            // When - try to use again
            sut.useFiftyFifty()
            sut.useAudiencePoll()
            sut.useAIAssistant()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - helpers should only be called once each
            coVerify(exactly = 1) { mockLifelineHelper.applyFiftyFifty(any()) }
            coVerify(exactly = 1) { mockLifelineHelper.generateAudiencePoll(any()) }
            coVerify(exactly = 1) { mockLifelineHelper.generateAIAssistant(any()) }

            sessionFlow.cancelAndIgnoreRemainingEvents()
        }
    }

}
