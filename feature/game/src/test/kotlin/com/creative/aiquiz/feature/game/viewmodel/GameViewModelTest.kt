package com.creative.aiquiz.feature.game.viewmodel

import app.cash.turbine.test
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.repo.message.TextContentRepository
import com.creative.aiquiz.data.repo.question.QuestionRepository
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineHelper
import com.creative.aiquiz.feature.game.domain.manage.GameAction
import com.creative.aiquiz.feature.game.domain.manage.GameFeedbackController
import com.creative.aiquiz.feature.game.domain.manage.GameOverlayQueueManager
import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import com.creative.aiquiz.feature.game.domain.manage.GameState
import com.creative.aiquiz.feature.game.domain.manage.GameStateMachine
import com.creative.aiquiz.feature.game.domain.manage.GameUiOverlay
import dev.drekt.core.ReduceResult
import com.creative.aiquiz.feature.game.domain.util.GameTimer
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val overlayFlow = MutableStateFlow<GameUiOverlay>(GameUiOverlay.None)

    private lateinit var mockStateMachine: GameStateMachine
    private lateinit var mockOverlayQueueManager: GameOverlayQueueManager
    private lateinit var mockGameTimer: GameTimer
    private lateinit var mockFeedbackController: GameFeedbackController
    private lateinit var mockTextContentRepository: TextContentRepository
    private lateinit var mockAnalyticsManager: AnalyticsManager
    private lateinit var mockQuestionRepository: QuestionRepository
    private lateinit var mockLifelineHelper: LifelineHelper
    private lateinit var mockUserProfileManager: UserProfileManager
    private lateinit var mockDispatchers: QzDispatchers

    private lateinit var viewModel: GameViewModel

    private val reducedActions = mutableListOf<GameAction>()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        reducedActions.clear()

        mockStateMachine = mockk()
        mockOverlayQueueManager = mockk(relaxed = true)
        mockGameTimer = mockk(relaxed = true)
        mockFeedbackController = mockk(relaxed = true)
        mockTextContentRepository = mockk(relaxed = true)
        mockAnalyticsManager = mockk(relaxed = true)
        mockQuestionRepository = mockk(relaxed = true)
        mockLifelineHelper = mockk(relaxed = true)
        mockUserProfileManager = mockk(relaxed = true)
        mockDispatchers = mockk(relaxed = true)

        every { mockOverlayQueueManager.currentOverlay } returns overlayFlow
        every { mockDispatchers.io } returns testDispatcher
        every { mockDispatchers.mainImmediate } returns testDispatcher

        every { mockStateMachine.reduce(any(), any()) } answers {
            reducedActions.add(secondArg())
            ReduceResult(firstArg<GameState>(), emptyList())
        }
    }

    @After
    fun tearDown() {
        clearAllMocks()
        Dispatchers.resetMain()
    }

    private fun createViewModel(): GameViewModel {
        return GameViewModel(
            reducer = mockStateMachine,
            overlayQueueManager = mockOverlayQueueManager,
            gameTimer = mockGameTimer,
            feedbackController = mockFeedbackController,
            textContentRepository = mockTextContentRepository,
            analyticsManager = mockAnalyticsManager,
            questionRepository = mockQuestionRepository,
            lifelineHelper = mockLifelineHelper,
            userProfileManager = mockUserProfileManager,
            dispatchers = mockDispatchers,
        )
    }

    // region Dispatch delegation

    @Test
    fun `startNewGame dispatches StartGame`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.startNewGame()
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.StartGame })
    }

    @Test
    fun `submitAnswer dispatches SubmitAnswer`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.submitAnswer("Option A")
        advanceUntilIdle()

        val action = reducedActions.filterIsInstance<GameAction.SubmitAnswer>().first()
        assertTrue(action.answer == "Option A")
    }

    @Test
    fun `toggleMoneyLadder dispatches ToggleMoneyLadder`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.toggleMoneyLadder(true)
        advanceUntilIdle()

        val action = reducedActions.filterIsInstance<GameAction.ToggleMoneyLadder>().first()
        assertTrue(action.show)
    }

    // endregion

    // region handleGameFeatureClick delegation

    @Test
    fun `handleGameFeatureClick FIFTY_FIFTY dispatches UseFiftyFifty`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.handleGameFeatureClick(GameFeatureButtonType.LIFELINE_FIFTY_FIFTY)
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.UseFiftyFifty })
    }

    @Test
    fun `handleGameFeatureClick AUDIENCE_POLL dispatches UseAudiencePoll`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.handleGameFeatureClick(GameFeatureButtonType.LIFELINE_AUDIENCE_POLL)
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.UseAudiencePoll })
    }

    @Test
    fun `handleGameFeatureClick AI_ASSISTANT dispatches UseAIAssistant`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.handleGameFeatureClick(GameFeatureButtonType.LIFELINE_AI_ASSISTANT)
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.UseAIAssistant })
    }

    @Test
    fun `handleGameFeatureClick WALK_AWAY dispatches ShowConfirmWalkAway`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.handleGameFeatureClick(GameFeatureButtonType.WALK_AWAY)
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.ShowConfirmWalkAway })
    }

    @Test
    fun `handleGameFeatureClick EXIT_GAME dispatches ShowConfirmExitGame`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.handleGameFeatureClick(GameFeatureButtonType.EXIT_GAME)
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.ShowConfirmExitGame })
    }

    // endregion

    // region GameDialogListener delegation

    @Test
    fun `onDismissDialog dispatches DismissOverlay with current overlay`() = runTest(testDispatcher) {
        overlayFlow.value = GameUiOverlay.MoneyLadder
        viewModel = createViewModel()
        viewModel.onDismissDialog()
        advanceUntilIdle()

        val action = reducedActions.filterIsInstance<GameAction.DismissOverlay>().first()
        assertTrue(action.currentOverlay is GameUiOverlay.MoneyLadder)
    }

    @Test
    fun `onConfirmWalkAway dispatches ConfirmWalkAway`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.onConfirmWalkAway()
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.ConfirmWalkAway })
    }

    @Test
    fun `onBackToMenu dispatches BackToMenu`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.onBackToMenu()
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.BackToMenu })
    }

    @Test
    fun `onPlayAgain dispatches PlayAgain`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.onPlayAgain()
        advanceUntilIdle()

        assertTrue(reducedActions.any { it is GameAction.PlayAgain })
    }

    @Test
    fun `onShareResult dispatches ShareResult`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.onShareResult("I won!")
        advanceUntilIdle()

        val action = reducedActions.filterIsInstance<GameAction.ShareResult>().first()
        assertTrue(action.text == "I won!")
    }

    // endregion

    // region Side effect forwarding

    @Test
    fun `dispatch forwards side effects to handlers`() = runTest(testDispatcher) {
        every { mockStateMachine.reduce(any(), any()) } answers {
            reducedActions.add(secondArg())
            ReduceResult(firstArg<GameState>(), listOf(GameSideEffect.NavigateToMenu))
        }

        viewModel = createViewModel()
        viewModel.gameEvents.test {
            viewModel.onBackToMenu()
            advanceUntilIdle()

            val event = awaitItem()
            assertTrue(event is GameEvent.NavigateToMenu)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region timerUiState

    @Test
    fun `timerUiState should be null when timerData is not initialized`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.timerUiState.test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region Feedback reset

    @Test
    fun `startNewGame resets timer thresholds`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.startNewGame()
        advanceUntilIdle()

        verify { mockFeedbackController.resetTimerThresholds() }
    }

    // endregion
}
