package com.creative.aiquiz.feature.game.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.feature.game.domain.manage.AnswerRevealState
import com.creative.aiquiz.feature.game.domain.manage.GameManager
import com.creative.aiquiz.feature.game.domain.manage.GamePhase
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.data.repo.haptic.HapticManager
import com.creative.aiquiz.data.repo.haptic.HapticType
import com.creative.aiquiz.data.repo.message.TextContentRepository
import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.core.config.PremiumGateConfig
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManager
import com.creative.aiquiz.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.feature.game.screen.GameScreenUiState
import com.creative.aiquiz.feature.game.screen.toGameScreenUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

class GameViewModel(
    private val gameManager: GameManager,
    private val textContentRepository: TextContentRepository,
    private val audioManager: AudioManager,
    private val analyticsManager: AnalyticsManager,
    private val hapticManager: HapticManager,
    private val subscriptionManager: SubscriptionManager,
    private val premiumGateConfig: PremiumGateConfig,
) : ViewModel(), IGameViewModel {

    companion object {
        private const val TAG = "GameViewModel"
    }

    // Track question index for sound triggers
    private var lastQuestionIndex = -1

    // Track timer thresholds fired per question
    private val firedTimerThresholds = mutableSetOf<Int>()

    // Track delayed reveal haptic for cancellation
    private var revealHapticJob: Job? = null

    // Track last guaranteed amount for milestone detection
    private var lastGuaranteedAmount = 0L

    init {
        // Observe question changes to trigger sounds and reset timer thresholds
        viewModelScope.launch {
            gameManager.currentSession
                .map { session ->
                    if (session.isInitialized()) session.currentQuestionIndex else -1
                }
                .distinctUntilChanged()
                .collect { questionIndex ->
                    if (questionIndex >= 0) {
                        firedTimerThresholds.clear()
                        audioManager.playSoundEffect(AudioType.SoundEffect.QuestionOpening)

                        if (lastQuestionIndex in 0..<questionIndex) {
                            audioManager.playSoundEffect(AudioType.SoundEffect.LevelUp)
                            hapticManager.playHaptic(HapticType.LevelUp)
                        }
                        lastQuestionIndex = questionIndex
                    }
                }
        }

        // Observe answer reveal for correct/wrong sounds + correct-answer-reveal haptic
        viewModelScope.launch {
            gameManager.currentSession
                .map { it.gamePhase }
                .distinctUntilChanged()
                .collect { phase ->
                    if (phase is GamePhase.Answered && phase.revealState == AnswerRevealState.REVEALED) {
                        revealHapticJob?.cancel()
                        if (phase.isCorrect) {
                            audioManager.playSoundEffect(AudioType.SoundEffect.AnswerCorrect)
                            hapticManager.playHaptic(HapticType.AnswerCorrect)
                        } else {
                            audioManager.playSoundEffect(AudioType.SoundEffect.AnswerWrong)
                            hapticManager.playHaptic(HapticType.AnswerWrong)
                            revealHapticJob = viewModelScope.launch {
                                delay(400)
                                hapticManager.playHaptic(HapticType.CorrectAnswerReveal)
                            }
                        }
                    } else if (phase is GamePhase.GameOver || phase is GamePhase.Victory) {
                        revealHapticJob?.cancel()
                    }
                }
        }

        // Observe game end phases for audio + haptic feedback
        viewModelScope.launch {
            gameManager.currentSession
                .map { it.gamePhase }
                .distinctUntilChanged()
                .collect { phase ->
                    when (phase) {
                        is GamePhase.GameOver -> {
                            delay(500)
                            audioManager.playSoundEffect(AudioType.SoundEffect.GameOver)
                            hapticManager.playHaptic(HapticType.GameOver)
                        }
                        is GamePhase.Victory -> {
                            audioManager.playSoundEffect(AudioType.SoundEffect.Victory)
                            hapticManager.playHaptic(HapticType.Victory)
                        }
                        else -> { /* no-op */ }
                    }
                }
        }

        // Reset tracking state on game phase transitions (handles Play Again Q0→Q0)
        viewModelScope.launch {
            gameManager.currentSession
                .map { it.gamePhase }
                .distinctUntilChanged()
                .collect { phase ->
                    if (phase is GamePhase.NotStarted || phase is GamePhase.Loaded) {
                        firedTimerThresholds.clear()
                        lastGuaranteedAmount = 0L
                    }
                }
        }

        // Timer tension haptics — map to seconds to avoid 60fps churn
        viewModelScope.launch {
            gameManager.timerData
                .map { if (it.isInitialized()) (it.timeRemaining / 1000).toInt() else -1 }
                .distinctUntilChanged()
                .collect { secondsRemaining ->
                    if (secondsRemaining < 0) return@collect

                    when {
                        secondsRemaining <= 3 && firedTimerThresholds.add(3) -> {
                            hapticManager.playHaptic(HapticType.TimerCritical)
                        }
                        secondsRemaining <= 5 && firedTimerThresholds.add(5) -> {
                            hapticManager.playHaptic(HapticType.TimerCritical)
                        }
                        secondsRemaining <= 10 && firedTimerThresholds.add(10) -> {
                            audioManager.playSoundEffect(AudioType.SoundEffect.TimerWarning)
                            hapticManager.playHaptic(HapticType.TimerWarning)
                        }
                    }
                }
        }

        // Milestone haptics (safe haven reached)
        viewModelScope.launch {
            gameManager.currentSession
                .map { it.guaranteedAmount }
                .distinctUntilChanged()
                .drop(1)
                .collect { guaranteedAmount ->
                    if (guaranteedAmount > lastGuaranteedAmount && guaranteedAmount > 0L) {
                        hapticManager.playHaptic(HapticType.MilestoneReached)
                    }
                    lastGuaranteedAmount = guaranteedAmount
                }
        }
    }

    private val _isLoading = MutableStateFlow(false)
    private val _gameEvents = MutableSharedFlow<GameEvent>()
    override val gameEvents: SharedFlow<GameEvent> = _gameEvents.asSharedFlow()

    override val gameScreenUiState: StateFlow<GameScreenUiState> = combine(
        gameManager.currentSession,
        _isLoading,
        subscriptionManager.isPremium
    ) { session, isLoading, isPremium ->
        // When gate disabled, treat as effective premium to bypass upsell CTAs in GameEnded dialog.
        val effectiveIsPremium = !premiumGateConfig.isEnabled || isPremium
        session.toGameScreenUiState(textContentRepository, isLoading, effectiveIsPremium)
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameScreenUiState.empty
    )

    override val timerUiState: StateFlow<GameCountDownTimerUiState?> = gameManager.timerData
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

    private inline fun withButtonClick(crossinline block: suspend () -> Unit) {
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            hapticManager.playHaptic(HapticType.ButtonClick)
            block()
        }
    }

    override fun startNewGame() {
        Timber.tag(TAG).d("startNewGame()")
        viewModelScope.launch {
            gameManager.startGame()
            analyticsManager.logEvent(AnalyticsEvent.GAME_STARTED)
        }
    }

    override fun startDailyChallenge() {
        Timber.tag(TAG).d("startDailyChallenge()")
        viewModelScope.launch {
            gameManager.startDailyChallenge()
            analyticsManager.logEvent(AnalyticsEvent.GAME_STARTED, mapOf("mode" to "daily"))
        }
    }

    override fun submitAnswer(answer: String) {
        Timber.tag(TAG).d("submitAnswer: $answer")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.AnswerSelected)
            hapticManager.playHaptic(HapticType.AnswerSelected)
            gameManager.submitAnswer(answer)
            analyticsManager.logEvent(AnalyticsEvent.ANSWER_SUBMITTED)
        }
    }

    fun useFiftyFifty() {
        Timber.tag(TAG).d("useFiftyFifty()")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed)
            hapticManager.playHaptic(HapticType.LifelineUsed)
            gameManager.useFiftyFifty()
            analyticsManager.logEvent(
                AnalyticsEvent.LIFELINE_USED,
                mapOf(AnalyticsEvent.Param.LIFELINE_TYPE to "fifty_fifty")
            )
        }
    }

    fun useAudiencePoll() {
        Timber.tag(TAG).d("useAudiencePoll()")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed)
            hapticManager.playHaptic(HapticType.LifelineUsed)
            gameManager.useAudiencePoll()
            analyticsManager.logEvent(
                AnalyticsEvent.LIFELINE_USED,
                mapOf(AnalyticsEvent.Param.LIFELINE_TYPE to "audience_poll")
            )
        }
    }

    fun useAIAssistant() {
        Timber.tag(TAG).d("useAIAssistant()")
        viewModelScope.launch {
            audioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed)
            hapticManager.playHaptic(HapticType.LifelineUsed)
            gameManager.useAIAssistant()
            analyticsManager.logEvent(
                AnalyticsEvent.LIFELINE_USED,
                mapOf(AnalyticsEvent.Param.LIFELINE_TYPE to "ai_assistant")
            )
        }
    }

    fun showConfirmWalkAway() = withButtonClick {
        gameManager.showConfirmWalkAway()
    }

    fun showConfirmExitGame() = withButtonClick {
        gameManager.showConfirmExitGame()
    }

    override fun toggleMoneyLadder(show: Boolean) = withButtonClick {
        gameManager.toggleMoneyLadder(show)
    }

    override fun handleGameFeatureClick(type: GameFeatureButtonType) {
        Timber.tag(TAG).d("handleGameFeatureClick: $type")
        viewModelScope.launch {
            when (type) {
                GameFeatureButtonType.LIFELINE_FIFTY_FIFTY -> useFiftyFifty()
                GameFeatureButtonType.LIFELINE_AUDIENCE_POLL -> useAudiencePoll()
                GameFeatureButtonType.LIFELINE_AI_ASSISTANT -> useAIAssistant()
                GameFeatureButtonType.WALK_AWAY -> showConfirmWalkAway()
                GameFeatureButtonType.EXIT_GAME -> showConfirmExitGame()
            }
        }
    }

    override fun onDismissDialog() {
        Timber.tag(TAG).d("onDismissDialog")
        viewModelScope.launch {
            gameManager.handleDismissDialog()
        }
    }

    override fun onConfirmWalkAway() {
        Timber.tag(TAG).d("onConfirmWalkAway()")
        viewModelScope.launch {
            hapticManager.playHaptic(HapticType.WalkAwayConfirm)
            gameManager.walkAway()
        }
    }

    override fun onBackToMenu() {
        Timber.tag(TAG).d("onBackToMenu()")
        viewModelScope.launch {
            gameManager.recordGameEnded()
            analyticsManager.logEvent(AnalyticsEvent.GAME_COMPLETED)
            _gameEvents.emit(GameEvent.NavigateToMenu)
        }
    }

    override fun onPlayAgain() {
        Timber.tag(TAG).d("onPlayAgain()")
        viewModelScope.launch {
            gameManager.recordGameEnded()
            analyticsManager.logEvent(AnalyticsEvent.GAME_COMPLETED)
            gameManager.startGame()
        }
    }

    override fun onWatchAd() {
        Timber.tag(TAG).d("onWatchAd()")
        viewModelScope.launch {
            hapticManager.playHaptic(HapticType.WatchAdContinue)
            gameManager.watchAdAndContinue()
        }
    }

    override fun onWatchAdTimeout() {
        Timber.tag(TAG).d("onWatchAdTimeout()")
        viewModelScope.launch {
            gameManager.handleWatchAdTimeout()
        }
    }

    override fun onShareResult(text: String) {
        Timber.tag(TAG).d("onShareResult()")
        viewModelScope.launch {
            _gameEvents.emit(GameEvent.ShareResult(text))
        }
    }

    override fun onUpgradeClick() {
        viewModelScope.launch {
            _gameEvents.emit(GameEvent.NavigateToPaywall)
        }
    }

    override fun setPracticeMode(enabled: Boolean) {
        (gameManager as? com.creative.aiquiz.feature.game.domain.manage.GameManagerImpl)?.isPracticeMode = enabled
        Timber.tag(TAG).d("setPracticeMode: $enabled")
    }

    override fun onCleared() {
        super.onCleared()
        gameManager.stopTimer()
        Timber.tag(TAG).d("onCleared()")
    }
}
