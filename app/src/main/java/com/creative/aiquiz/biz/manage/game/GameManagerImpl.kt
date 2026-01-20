package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.creative.aiquiz.biz.manage.user.UserProfileManager
import com.creative.aiquiz.biz.repo.lifeline.LifelineHelper
import com.creative.aiquiz.biz.repo.lifeline.LifelineState
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.question.QuestionRepository
import com.creative.aiquiz.biz.repo.question.QuizData
import com.creative.aiquiz.biz.util.GameConfig
import com.creative.aiquiz.biz.util.GameTimer
import com.creative.aiquiz.biz.util.MoneyCalculator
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

/**
 * GameManager implementation with 3 separate StateFlows + queue overlay for performance.
 *
 * StateFlows: [_gamePhase] (progression), [_sessionData] (questions/lifelines/money), [_timerData] (60fps).
 * Coordinates [AnswerProcessor] for answer logic and [OverlayController] for UI overlays.
 *
 * @see GameManager for public interface
 * @see OverlayController for overlay management
 */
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

    /** Timer flow separated for 60fps updates without full session recomposition. */
    override val timerData: Flow<TimerData> = _timerData.asStateFlow()

    /** Combined session for backward compatibility. */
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

    /** Start a new game - loads questions and begins gameplay. */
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

    /** Load a new game with questions. Transitions: NotStarted -> Loaded. */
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

    /** Start the game after loading. Transitions: Loaded -> Playing. */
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

    /** Record game ended and update user stats. */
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

    /** Submit answer for current question. Handles correct, wrong, and timeout cases. */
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

        // Phase 3: Determine next state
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

    /** Load next question after correct answer. */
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

    /** Use 50:50 lifeline - removes 2 wrong answers. */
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

    /** Use audience poll lifeline. */
    override suspend fun useAudiencePoll() = withContext(dispatchers.io) {
        val session = _sessionData.value
        if (!session.canUseLifeline(LifelineType.AUDIENCE_POLL) || _gamePhase.value !is GamePhase.Playing) {
            return@withContext
        }

        val pollResults = lifelineHelper.generateAudiencePoll(session.currentQuestion)
        _sessionData.update { it.withLifelineUsed(LifelineType.AUDIENCE_POLL) }
        overlayController.showAudiencePollResults(_gamePhase.value, pollResults)
    }

    /** Use AI assistant lifeline. */
    override suspend fun useAIAssistant() = withContext(dispatchers.io) {
        val session = _sessionData.value
        if (!session.canUseLifeline(LifelineType.AI_ASSISTANT) || _gamePhase.value !is GamePhase.Playing) {
            return@withContext
        }

        val aiData = lifelineHelper.generateAIAssistant(session.currentQuestion)
        _sessionData.update { it.withLifelineUsed(LifelineType.AI_ASSISTANT) }
        overlayController.showAIAssistantHint(
            _gamePhase.value,
            aiData.selectedAnswer,
            aiData.hint,
            aiData.confidence
        )
    }

    /** Hide explanation overlay and proceed to next state. */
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

    /** Dismiss current overlay without side effects. */
    internal suspend fun dismissCurrentOverlay(): Unit = withContext(dispatchers.io) {
        handleOverlayTransition(overlayController.dismissCurrent())
    }

    /** Handle dialog dismissal based on current overlay type. */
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

    /** Execute timer action from overlay transition result. */
    internal fun handleOverlayTransition(result: OverlayController.OverlayTransitionResult) = when (result.timerAction) {
        OverlayController.TimerAction.PAUSE -> gameTimer.pause()
        OverlayController.TimerAction.RESUME -> gameTimer.resume()
        OverlayController.TimerAction.NONE -> Unit
    }

    /** Toggle money ladder overlay visibility. */
    override suspend fun toggleMoneyLadder(show: Boolean) {
        (if (show) {
            overlayController.showMoneyLadder(_gamePhase.value)
        } else {
            overlayController.dismissCurrent()
        })?.let { transitionResult ->
            handleOverlayTransition(transitionResult)
        }
    }

    /** Show walk away confirmation dialog. */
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

    /** Confirm walk away and end game with current earnings. */
    override suspend fun walkAway() = withContext(dispatchers.io) {
        val session = _sessionData.value
        require(session.isInitialized()) { "No active game session" }

        val amount = MoneyCalculator.walkAwayAmount(session.guaranteedAmount, session.moneyEarned)
        Timber.tag(TAG).i("walkAway: taking %d", amount)

        stopTimer()
        overlayController.clear()
        transitionPhase(GamePhase.Victory(amount))
    }

    /** Show exit game confirmation dialog. */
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

    /** Watch ad and continue playing after wrong answer. */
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

    /** Handle watch ad prompt timeout. */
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

    /** Handle timer timeout - submits empty answer. */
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
