package com.creative.kta.feature.game.viewmodel

import androidx.lifecycle.viewModelScope
import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.repository.message.TextContentRepository
import com.creative.kta.domain.repository.question.QuestionRepository
import com.creative.kta.domain.service.analytics.AnalyticsManager
import com.creative.kta.domain.manage.user.UserProfileManager
import com.creative.kta.feature.game.dialog.GameDialog
import com.creative.kta.feature.game.domain.lifeline.LifelineHelper
import com.creative.kta.feature.game.domain.manage.AnswerProcessor
import com.creative.kta.feature.game.domain.manage.GameAction
import com.creative.kta.feature.game.domain.manage.GameAsyncOp
import com.creative.kta.feature.game.domain.manage.GameAsyncOpExecutor
import com.creative.kta.feature.game.domain.manage.GameFeedbackController
import com.creative.kta.feature.game.domain.manage.GameOverlayQueueManager
import com.creative.kta.feature.game.domain.manage.GameSideEffect
import com.creative.kta.feature.game.domain.manage.GameState
import com.creative.kta.feature.game.domain.manage.GameStateMachine
import com.creative.kta.feature.game.domain.manage.TimerData
import com.creative.kta.feature.game.domain.manage.handler.AnalyticsSideEffectHandler
import com.creative.kta.feature.game.domain.manage.handler.FeedbackSideEffectHandler
import com.creative.kta.feature.game.domain.manage.handler.GameStatsSideEffectHandler
import com.creative.kta.feature.game.domain.manage.handler.NavigationSideEffectHandler
import com.creative.kta.feature.game.domain.manage.handler.OverlaySideEffectHandler
import com.creative.kta.feature.game.domain.manage.handler.TimerSideEffectHandler
import com.creative.kta.feature.game.domain.util.GameTimer
import com.creative.kta.feature.game.screen.GameScreenUiState
import com.creative.kta.feature.game.screen.buildGameDialog
import com.creative.kta.feature.game.screen.toGameScreenUiState
import com.creative.kta.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonType
import dev.drekt.android.DreStoreViewModel
import dev.drekt.core.SideEffectHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

class GameViewModel(
    reducer: GameStateMachine,
    private val overlayQueueManager: GameOverlayQueueManager,
    gameTimer: GameTimer,
    private val feedbackController: GameFeedbackController,
    private val textContentRepository: TextContentRepository,
    analyticsManager: AnalyticsManager,
    questionRepository: QuestionRepository,
    lifelineHelper: LifelineHelper,
    userProfileManager: UserProfileManager,
    dispatchers: QzDispatchers,
) : DreStoreViewModel<GameState, GameAction, GameSideEffect, GameAsyncOp>(
    reducer = reducer,
    dispatchContext = dispatchers.mainImmediate,
), IGameViewModel {

    companion object {
        private const val TAG = "GameViewModel"
        private const val ANSWER_REVEAL_DELAY_MS = 1500L
        private const val EXPLANATION_SHOW_DELAY_MS = 1000L

        private val FEATURE_BUTTON_ACTIONS = mapOf(
            GameFeatureButtonType.LIFELINE_FIFTY_FIFTY to GameAction.UseFiftyFifty,
            GameFeatureButtonType.LIFELINE_AUDIENCE_POLL to GameAction.UseAudiencePoll,
            GameFeatureButtonType.LIFELINE_AI_ASSISTANT to GameAction.UseAIAssistant,
            GameFeatureButtonType.WALK_AWAY to GameAction.ShowConfirmWalkAway,
            GameFeatureButtonType.EXIT_GAME to GameAction.ShowConfirmExitGame,
        )
    }

    // region Async executor

    private val asyncOpExecutor = GameAsyncOpExecutor(
        questionRepository = questionRepository,
        lifelineHelper = lifelineHelper,
        answerProcessor = AnswerProcessor(),
        dispatchers = dispatchers,
    )

    // endregion

    // region DreStoreViewModel overrides

    override val initialState: GameState = GameState.initial

    // endregion

    // region ViewModel-owned state (not part of DRE state)

    private val _timerData = MutableStateFlow(TimerData.empty())
    private val _gameEvents = MutableSharedFlow<GameEvent>()

    override val gameEvents: SharedFlow<GameEvent> = _gameEvents.asSharedFlow()

    // endregion

    // region Side effect handlers (fire-and-forget only)

    override val sideEffectHandlers: List<SideEffectHandler<GameSideEffect>> = listOf(
        TimerSideEffectHandler(
            gameTimer = gameTimer,
            onTimerStart = { totalMs ->
                _timerData.update { TimerData(timeRemaining = totalMs, totalTime = totalMs) }
            },
            onTick = { remaining ->
                _timerData.update { it.copy(timeRemaining = remaining) }
                feedbackController.onTimerTick((remaining / 1000).toInt())
            },
            onTimerComplete = { dispatch(GameAction.TimeOut) },
        ),
        GameStatsSideEffectHandler(userProfileManager, dispatchers),
        FeedbackSideEffectHandler(feedbackController),
        AnalyticsSideEffectHandler(analyticsManager),
        OverlaySideEffectHandler(overlayQueueManager),
        NavigationSideEffectHandler(_gameEvents),
    )

    // endregion

    // region Async operations

    override suspend fun executeAsyncOp(op: GameAsyncOp, stateSnapshot: GameState) {
        Timber.tag(TAG).d("executeAsyncOp: %s", op::class.simpleName)
        val session = stateSnapshot.session
        when (op) {
            is GameAsyncOp.LoadGame -> {
                val (loadedSession, timePerQuestion) = asyncOpExecutor.loadGame()
                dispatch(GameAction.GameLoaded(loadedSession, timePerQuestion))
            }

            is GameAsyncOp.ProcessAnswer -> {
                val result = asyncOpExecutor.processAnswer(op.answer, session)
                delay(ANSWER_REVEAL_DELAY_MS.milliseconds)
                dispatch(GameAction.AnswerRevealed(result))
            }

            is GameAsyncOp.ShowExplanation -> {
                delay(EXPLANATION_SHOW_DELAY_MS.milliseconds)
                dispatch(GameAction.ShowExplanation(op.isCorrect, op.wrongAnswer))
            }

            is GameAsyncOp.LoadNextQuestion -> {
                dispatch(GameAction.NextQuestionLoaded)
            }

            is GameAsyncOp.RequestFiftyFifty -> {
                val updatedSession = asyncOpExecutor.requestFiftyFifty(session)
                dispatch(GameAction.FiftyFiftyApplied(updatedSession))
            }

            is GameAsyncOp.RequestAudiencePoll -> {
                val results = asyncOpExecutor.requestAudiencePoll(session)
                dispatch(GameAction.AudiencePollResult(results))
            }

            is GameAsyncOp.RequestAIAssistant -> {
                val data = asyncOpExecutor.requestAIAssistant(session)
                dispatch(GameAction.AIAssistantResult(data))
            }
        }
    }

    // endregion

    // region UI StateFlows

    override val gameScreenUiState: StateFlow<GameScreenUiState> = state.map { gameState ->
        gameState.session.toGameScreenUiState(gamePhase = gameState.phase)
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameScreenUiState.empty
    )

    override val dialogState: StateFlow<GameDialog> = combine(
        state,
        overlayQueueManager.currentOverlay,
    ) { gameState, overlay ->
        if (!gameState.session.isInitialized()) GameDialog.Hidden
        else gameState.session.buildGameDialog(textContentRepository, overlay = overlay)
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameDialog.Hidden
    )

    override val timerUiState: StateFlow<GameCountDownTimerUiState?> = _timerData
        .map { timerData ->
            if (timerData.isInitialized()) {
                GameCountDownTimerUiState(
                    totalTime = timerData.totalTime,
                    remainingTime = timerData.timeRemaining
                )
            } else {
                null
            }
        }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    // endregion

    // region IGameViewModel delegation

    override fun startNewGame() {
        resetGameSession()
        dispatch(GameAction.StartGame)
    }

    override fun submitAnswer(answer: String) = dispatch(GameAction.SubmitAnswer(answer))

    override fun toggleMoneyLadder(show: Boolean) = dispatch(GameAction.ToggleMoneyLadder(show))

    override fun handleGameFeatureClick(type: GameFeatureButtonType) {
        Timber.tag(TAG).d("handleGameFeatureClick: %s", type)
        FEATURE_BUTTON_ACTIONS[type]?.let { dispatch(it) }
    }

    // endregion

    // region GameDialogListener delegation

    override fun onDismissDialog() {
        val currentOverlay = overlayQueueManager.currentOverlay.value
        dispatch(GameAction.DismissOverlay(currentOverlay))
    }

    override fun onConfirmWalkAway() = dispatch(GameAction.ConfirmWalkAway)

    override fun onBackToMenu() = dispatch(GameAction.BackToMenu)

    override fun onPlayAgain() {
        resetGameSession()
        dispatch(GameAction.PlayAgain)
    }

    private fun resetGameSession() {
        feedbackController.resetTimerThresholds()
        _timerData.update { TimerData.empty() }
    }

    override fun onShareResult(text: String) = dispatch(GameAction.ShareResult(text))

    // endregion
}
