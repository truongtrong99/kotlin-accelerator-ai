package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.core.dispatchers.QzDispatchers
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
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
    private val userProfileManager: UserProfileManager
) : GameManager {

    companion object {
        private const val TAG = "GameManagerImpl"
        private const val ANSWER_REVEAL_DELAY_MS = 1200L
    }

    private var currentConfig: GameConfig = GameConfig.Default

    private val _gamePhase = MutableStateFlow<GamePhase>(GamePhase.NotStarted)
    private val _sessionData = MutableStateFlow(SessionData.empty())
    private val _timerData = MutableStateFlow(TimerData.empty())

    override val timerData: Flow<TimerData> = _timerData.asStateFlow()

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
            watchAdCount = session.watchAdCount
        )
    }

    override suspend fun startGame() {
        resetGameInternal()
        loadNewGame(GameConfig.Default)
        startGameInternal()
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

        Timber.tag(TAG).i(
            "recordGameEnded: phase=%s money=%d questions=%d",
            session.gamePhase::class.simpleName, moneyWon, session.currentQuestionIndex + 1
        )
        userProfileManager.addGameStats(
            moneyWon = moneyWon,
            questionCount = session.currentQuestionIndex + 1L
        )
    }

    override suspend fun submitAnswer(answer: String) = withContext(dispatchers.io) {
        val session = _sessionData.value
        require(session.isInitialized()) { "No active game session" }

        if (_gamePhase.value !is GamePhase.Playing) {
            Timber.tag(TAG).w("submitAnswer: ignored, not in Playing phase")
            return@withContext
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
            if (answerProcessor.canWatchAdToContinue(session.watchAdCount)) {
                showWatchAdPrompt()
            } else {
                showExplanation(false, answer)
            }
        }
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

        _sessionData.update { it.copy(watchAdCount = session.watchAdCount - 1) }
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
