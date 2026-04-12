package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.core.config.PremiumGateConfig
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.repo.daily.DailyChallengeRepository
import com.creative.aiquiz.data.repo.history.GameHistoryEntry
import com.creative.aiquiz.data.repo.history.GameHistoryRepository
import com.creative.aiquiz.domain.manage.achievement.AchievementDefinition
import com.creative.aiquiz.domain.manage.achievement.AchievementManager
import com.creative.aiquiz.domain.manage.achievement.GameResult
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManager
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineHelper
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineState
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineType
import com.creative.aiquiz.data.repo.question.QuestionRepository
import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.feature.game.domain.util.GameConfig
import com.creative.aiquiz.feature.game.domain.util.GameTimer
import com.creative.aiquiz.feature.game.domain.util.MoneyCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID

class GameManagerImpl(
    private val questionRepository: QuestionRepository,
    private val lifelineHelper: LifelineHelper,
    private val answerProcessor: AnswerProcessor,
    private val overlayController: OverlayController,
    private val dispatchers: QzDispatchers,
    private val gameTimer: GameTimer,
    private val userProfileManager: UserProfileManager,
    private val gameHistoryRepository: GameHistoryRepository,
    private val subscriptionManager: SubscriptionManager,
    private val premiumGateConfig: PremiumGateConfig,
    private val achievementManager: AchievementManager,
    private val dailyChallengeRepository: DailyChallengeRepository
) : GameManager {

    companion object {
        private const val TAG = "GameManagerImpl"
        private const val ANSWER_REVEAL_DELAY_MS = 1200L
    }

    private var currentConfig: GameConfig = GameConfig.Default
    private var gameStartTimeMs: Long = 0L
    var isPracticeMode: Boolean = false

    // Effective premium state: true when gate disabled (bypass upsell)
    // OR when subscription genuinely active.
    val isPremium: Boolean
        get() = !premiumGateConfig.isEnabled || subscriptionManager.isPremium.value

    private val answerMutex = Mutex()
    private val _gamePhase = MutableStateFlow<GamePhase>(GamePhase.NotStarted)
    private val _sessionData = MutableStateFlow(SessionData.empty())
    private val _timerData = MutableStateFlow(TimerData.empty())
    private val _achievementEvents = MutableSharedFlow<List<AchievementDefinition>>()

    override val timerData: Flow<TimerData> = _timerData.asStateFlow()
    override val achievementEvents: SharedFlow<List<AchievementDefinition>> = _achievementEvents.asSharedFlow()

    override val currentSession: Flow<CurrentGameSession> = combine(
        _gamePhase,
        overlayController.currentOverlay,
        _sessionData
    ) { phase, overlay, session ->
        CurrentGameSession(
            sessionId = session.sessionId,
            questions = session.questions,
            currentQuestionIndex = session.currentQuestionIndex,
            availableLifelines = session.availableLifelines,
            moneyEarned = session.moneyEarned,
            guaranteedAmount = session.guaranteedAmount,
            gamePhase = phase,
            uiOverlay = overlay,
            watchAdCount = session.watchAdCount,
            isDailyChallenge = session.isDailyChallenge
        )
    }

    override suspend fun startGame() {
        resetGameInternal()
        loadNewGame(GameConfig.Default)
        startGameInternal()
    }

    override suspend fun startDailyChallenge() {
        resetGameInternal()
        loadDailyGame()
        startGameInternal()
    }

    private suspend fun loadDailyGame() = withContext(dispatchers.io) {
        val seed = java.time.LocalDate.now().toEpochDay().toInt()
        val config = GameConfig.Default
        currentConfig = config

        val questions = questionRepository.getQuestionsBySeed(
            seed = seed,
            questionsPerDifficulty = config.questionsPerDifficulty
        )

        _sessionData.update {
            SessionData(
                sessionId = UUID.randomUUID().toString(),
                questions = questions,
                currentQuestionIndex = 0,
                availableLifelines = config.enabledLifelines.map { type ->
                    LifelineState(type = type, isUsed = false, isAvailable = true)
                },
                moneyEarned = 0L,
                guaranteedAmount = 0L,
                watchAdCount = config.watchAdCount,
                isDailyChallenge = true
            )
        }
        transitionPhase(GamePhase.Loaded)
        Timber.tag(TAG).d("loadDailyGame: completed with %d questions (seed=%d)", questions.size, seed)
    }

    fun resetGameInternal() {
        Timber.tag(TAG).d("resetGame")
        stopTimer()
        _gamePhase.update { GamePhase.NotStarted }
        overlayController.clear()
        _sessionData.update { SessionData.empty() }
        _timerData.update { TimerData.empty() }
    }

    private suspend fun loadNewGame(config: GameConfig = GameConfig.Default) = withContext(dispatchers.io) {
        Timber.tag(TAG).d("loadNewGame: config=%s", config)
        currentConfig = config
        val questions = buildListQuestions()
        _sessionData.update {
            SessionData(
                sessionId = UUID.randomUUID().toString(),
                questions = questions,
                currentQuestionIndex = 0,
                availableLifelines = config.enabledLifelines.map { type ->
                    LifelineState(
                        type = type,
                        isUsed = false,
                        isAvailable = true
                    )
                },
                moneyEarned = 0L,
                guaranteedAmount = 0L,
                watchAdCount = config.watchAdCount
            )
        }
        transitionPhase(GamePhase.Loaded)
        Timber.tag(TAG).d("loadNewGame: completed with %d questions", questions.size)
    }

    private suspend fun startGameInternal() = withContext(dispatchers.io) {
        Timber.tag(TAG).d("startGameInternal")
        require(_sessionData.value.isInitialized()) { "No loaded game session" }

        gameStartTimeMs = System.currentTimeMillis()
        transitionPhase(GamePhase.Playing)
        _timerData.update {
            TimerData(
                timeRemaining = currentConfig.timePerQuestion,
                totalTime = currentConfig.timePerQuestion
            )
        }
        startTimer()
    }

    override suspend fun recordGameEnded(): Unit = withContext(dispatchers.io) {
        val session = currentSession.first()
        require(session.isInitialized()) { "No active game session" }

        val moneyWon = when (session.gamePhase) {
            is GamePhase.Victory -> session.moneyEarned
            is GamePhase.GameOver -> session.guaranteedAmount
            is GamePhase.Playing -> MoneyCalculator.walkAwayAmount(
                guaranteedAmount = session.guaranteedAmount,
                moneyEarned = session.moneyEarned
            )

            else -> session.guaranteedAmount
        }

        val questionsCorrect = when (session.gamePhase) {
            is GamePhase.Victory -> {
                val answeredAll = session.currentQuestionIndex >= session.questions.size - 1
                if (answeredAll) session.questions.size else session.currentQuestionIndex
            }
            else -> session.currentQuestionIndex
        }

        Timber.tag(TAG).i(
            "recordGameEnded: phase=%s money=%d correct=%d/%d practice=%b",
            session.gamePhase::class.simpleName, moneyWon, questionsCorrect, session.questions.size, isPracticeMode
        )

        // Skip stats and history recording in practice mode
        if (!isPracticeMode) {
            userProfileManager.addGameStats(
                moneyWon = moneyWon,
                questionCount = session.currentQuestionIndex + 1L
            )

            val mostCommonCategory = session.questions
                .groupBy { it.category }
                .maxByOrNull { it.value.size }?.key ?: ""

            gameHistoryRepository.addEntry(
                GameHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    moneyEarned = moneyWon,
                    questionsCorrect = questionsCorrect,
                    totalQuestions = session.questions.size,
                    isVictory = session.gamePhase is GamePhase.Victory,
                    timestampMs = System.currentTimeMillis(),
                    category = mostCommonCategory
                )
            )
        }

        // Daily challenge completion
        if (session.isDailyChallenge) {
            try {
                dailyChallengeRepository.markCompleted(moneyWon, questionsCorrect)
            } catch (e: Exception) {
                Timber.tag(TAG).e(e, "Failed to mark daily challenge completed")
            }
        }

        // Achievement check (skip practice mode)
        if (!isPracticeMode) {
            try {
                val gameResult = GameResult(
                    moneyEarned = moneyWon,
                    questionsCorrect = questionsCorrect,
                    totalQuestions = session.questions.size,
                    isVictory = session.gamePhase is GamePhase.Victory,
                    durationMs = System.currentTimeMillis() - gameStartTimeMs,
                    category = session.questions.firstOrNull()?.category ?: "",
                    isDailyChallenge = session.isDailyChallenge
                )
                val newlyUnlocked = achievementManager.checkAndUnlock(gameResult)
                if (newlyUnlocked.isNotEmpty()) {
                    _achievementEvents.emit(newlyUnlocked)
                }
            } catch (e: Exception) {
                Timber.tag(TAG).e(e, "Achievement check failed")
            }
        }
    }

    override suspend fun submitAnswer(answer: String) = withContext(dispatchers.io) {
        answerMutex.withLock {
        val session = _sessionData.value
        require(session.isInitialized()) { "No active game session" }

        if (_gamePhase.value !is GamePhase.Playing) {
            Timber.tag(TAG).w("submitAnswer: ignored, not in Playing phase")
            return@withLock
        }

        Timber.tag(TAG).d("submitAnswer: answer=%s", answer)
        pauseTimer()

        // Phase 1: Show pending state
        val result = answerProcessor.processAnswer(
            answer = answer,
            question = session.currentQuestion,
            questionIndex = session.currentQuestionIndex,
            currentGuaranteed = session.guaranteedAmount
        )

        transitionPhase(GamePhase.Answered(answer, result.isCorrect, AnswerRevealState.PENDING))
        delay(ANSWER_REVEAL_DELAY_MS)

        // Phase 2: Reveal result
        transitionPhase(GamePhase.Answered(answer, result.isCorrect, AnswerRevealState.REVEALED))

        if (result.isCorrect) {
            _sessionData.update {
                it.copy(
                    moneyEarned = result.newMoneyEarned,
                    guaranteedAmount = result.newGuaranteedAmount
                )
            }
        }

        delay(ANSWER_REVEAL_DELAY_MS)

        if (result.isCorrect) {
            showExplanation(true)
        } else {
            if (!isPremium && answerProcessor.canWatchAdToContinue(session.watchAdCount)) {
                showWatchAdPrompt()
            } else {
                showExplanation(false, answer)
            }
        }
        } // answerMutex.withLock
    }

    override suspend fun loadNextQuestion() = withContext(dispatchers.io) {
        val session = _sessionData.value
        require(session.isInitialized()) { "No active game session" }

        if (!answerProcessor.hasMoreQuestions(session.currentQuestionIndex, session.questions.size)) {
            Timber.tag(TAG).i("Victory! Total earned: %d", session.moneyEarned)
            transitionPhase(GamePhase.Victory(session.moneyEarned))
            stopTimer()
            return@withContext
        }

        _sessionData.update {
            it.copy(currentQuestionIndex = it.currentQuestionIndex + 1)
        }
        _timerData.update {
            TimerData(
                timeRemaining = currentConfig.timePerQuestion,
                totalTime = currentConfig.timePerQuestion
            )
        }
        overlayController.clear()
        transitionPhase(GamePhase.Playing)
        startTimer()
    }

    override suspend fun useFiftyFifty() = withContext(dispatchers.io) {
        val session = _sessionData.value
        if (!session.canUseLifeline(LifelineType.FIFTY_FIFTY) || _gamePhase.value !is GamePhase.Playing) {
            return@withContext
        }

        val newOptions = lifelineHelper.applyFiftyFifty(session.currentQuestion)
        val updatedQuestions = session.questions.mapIndexed { idx, q ->
            if (idx == session.currentQuestionIndex) q.copy(options = newOptions) else q
        }
        _sessionData.update {
            it.withLifelineUsed(LifelineType.FIFTY_FIFTY).copy(questions = updatedQuestions)
        }
    }

    override suspend fun useAudiencePoll() = withContext(dispatchers.io) {
        val session = _sessionData.value
        if (!session.canUseLifeline(LifelineType.AUDIENCE_POLL) || _gamePhase.value !is GamePhase.Playing) {
            return@withContext
        }

        val pollResults = lifelineHelper.generateAudiencePoll(session.currentQuestion)
        _sessionData.update { it.withLifelineUsed(LifelineType.AUDIENCE_POLL) }
        overlayController.showAudiencePollResults(_gamePhase.value, pollResults)
    }

    override suspend fun useAIAssistant() = withContext(dispatchers.io) {
        val session = _sessionData.value
        if (!session.canUseLifeline(LifelineType.AI_ASSISTANT) || _gamePhase.value !is GamePhase.Playing) {
            return@withContext
        }

        // Mark lifeline as used immediately
        _sessionData.update { it.withLifelineUsed(LifelineType.AI_ASSISTANT) }

        // Phase 1: Show loading state and pause timer
        overlayController.showAIAssistantLoading(_gamePhase.value)?.let {
            handleOverlayTransition(it)
        }

        // Phase 2: Get AI hint (suspends while API call happens)
        val aiData = lifelineHelper.generateAIAssistant(session.currentQuestion)

        overlayController.updateAIAssistantHint(
            aiData.selectedAnswer,
            aiData.hint,
            aiData.confidence
        )
    }

    suspend fun hideAIExplanation() {
        val overlay = overlayController.currentOverlay.value
        if (overlay !is UIOverlay.Explanation) return

        overlayController.dismissCurrent()

        if (overlay.isCorrect) {
            loadNextQuestion()
        } else {
            val session = _sessionData.value
            transitionPhase(GamePhase.GameOver(session.guaranteedAmount))
        }
    }

    internal suspend fun dismissCurrentOverlay(): Unit = withContext(dispatchers.io) {
        handleOverlayTransition(overlayController.dismissCurrent())
    }

    override suspend fun handleDismissDialog(): Unit = withContext(dispatchers.io) {
        when (overlayController.currentOverlay.value) {
            is UIOverlay.ConfirmWalkAway,
            is UIOverlay.ConfirmExitGame,
            is UIOverlay.AudiencePollResults,
            is UIOverlay.AIAssistantHint -> dismissCurrentOverlay()
            is UIOverlay.Explanation -> hideAIExplanation()
            is UIOverlay.MoneyLadder -> toggleMoneyLadder(false)
            UIOverlay.None, UIOverlay.WatchAdPrompt -> Unit
        }
    }

    private fun showExplanation(isCorrect: Boolean, wrongAnswer: String? = null) =
        overlayController.showExplanation(isCorrect, wrongAnswer)

    private fun showWatchAdPrompt() = overlayController.showWatchAdPrompt()

    internal fun handleOverlayTransition(result: OverlayController.OverlayTransitionResult) = when (result.timerAction) {
        OverlayController.TimerAction.PAUSE -> gameTimer.pause()
        OverlayController.TimerAction.RESUME -> gameTimer.resume()
        OverlayController.TimerAction.NONE -> Unit
    }

    override suspend fun toggleMoneyLadder(show: Boolean) {
        (if (show) {
            overlayController.showMoneyLadder(_gamePhase.value)
        } else {
            overlayController.dismissCurrent()
        })?.let { transitionResult ->
            handleOverlayTransition(transitionResult)
        }
    }

    override suspend fun showConfirmWalkAway() {
        val session = _sessionData.value
        overlayController.showConfirmWalkAway(
            _gamePhase.value,
            session.guaranteedAmount,
            session.moneyEarned
        )?.let { result ->
            handleOverlayTransition(result)
        }
    }

    override suspend fun walkAway() = withContext(dispatchers.io) {
        val session = _sessionData.value
        require(session.isInitialized()) { "No active game session" }

        val amount = MoneyCalculator.walkAwayAmount(session.guaranteedAmount, session.moneyEarned)
        Timber.tag(TAG).i("walkAway: taking %d", amount)

        stopTimer()
        overlayController.clear()
        transitionPhase(GamePhase.Victory(amount))
    }

    override suspend fun showConfirmExitGame() {
        val session = _sessionData.value
        overlayController.showConfirmExitGame(
            _gamePhase.value,
            session.guaranteedAmount,
            session.moneyEarned
        )?.let { result ->
            handleOverlayTransition(result)
        }
    }

    override suspend fun watchAdAndContinue() = withContext(dispatchers.io) {
        val session = _sessionData.value
        require(session.isInitialized()) { "No active game session" }

        if (overlayController.currentOverlay.value !is UIOverlay.WatchAdPrompt) return@withContext
        if (session.watchAdCount < 1) {
            Timber.tag(TAG).w("watchAdAndContinue: no ads remaining")
            return@withContext
        }

        _sessionData.update { it.copy(watchAdCount = it.watchAdCount - 1) }
        overlayController.dismissCurrent()
        _timerData.update {
            TimerData(
                timeRemaining = currentConfig.timePerQuestion,
                totalTime = currentConfig.timePerQuestion
            )
        }
        transitionPhase(GamePhase.Playing)
        startTimer()
    }

    override suspend fun handleWatchAdTimeout() = withContext(dispatchers.io) {
        if (overlayController.currentOverlay.value !is UIOverlay.WatchAdPrompt) return@withContext
        showExplanation(false)
    }

    override fun stopTimer() = gameTimer.stop()

    private fun startTimer() = gameTimer.start(
        totalMillis = currentConfig.timePerQuestion,
        onTick = { remaining -> _timerData.update { it.copy(timeRemaining = remaining) } },
        onComplete = ::handleTimerTimeout
    )

    override fun pauseTimer() = gameTimer.pause()

    override fun resumeTimer() = gameTimer.resume()

    private suspend fun handleTimerTimeout() {
        Timber.tag(TAG).d("Timer timeout - auto-submitting empty answer")
        submitAnswer(AnswerProcessor.TIMEOUT_ANSWER)
    }

    private fun transitionPhase(newPhase: GamePhase) {
        val currentPhase = _gamePhase.value
        GamePhaseTransitions.validate(currentPhase, newPhase)
        Timber.tag(TAG).d(
            "Phase transition: %s -> %s",
            currentPhase::class.simpleName, newPhase::class.simpleName
        )
        _gamePhase.update { newPhase }
    }

    private suspend fun buildListQuestions(): List<QuizData> = withContext(dispatchers.io) {
        val questions = mutableListOf<QuizData>()
        currentConfig.questionsPerDifficulty.forEach { (difficulty, count) ->
            questions.addAll(
                questionRepository.getQuestionsByDifficulty(difficulty, count, emptyList())
            )
        }
        require(questions.size == currentConfig.totalQuestions) {
            "Insufficient questions: expected ${currentConfig.totalQuestions}, got ${questions.size}"
        }
        questions
    }
}
