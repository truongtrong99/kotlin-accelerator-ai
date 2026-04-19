package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.model.LifelineType
import com.creative.aiquiz.feature.game.domain.util.MoneyCalculator
import dev.drekt.core.ReduceResult
import dev.drekt.core.Reducer
import kotlinx.collections.immutable.toPersistentMap

/**
 * Pure reducer: (GameState, GameAction) → ReduceResult(state, sideEffects, asyncOp?).
 * No I/O, no coroutines, no side effects — fully deterministic and testable without mocks.
 */
class GameStateMachine : Reducer<GameState, GameAction, GameSideEffect, GameAsyncOp> {

    private val handlers:
        Map<Class<out GameAction>, (GameState, GameAction) -> ReduceResult<GameState, GameSideEffect, GameAsyncOp>> = mapOf(
        GameAction.StartGame::class.java to { state, _ -> handleStartGame(state) },
        GameAction.GameLoaded::class.java to { state, action -> handleGameLoaded(state, action as GameAction.GameLoaded) },
        GameAction.SubmitAnswer::class.java to { state, action -> handleSubmitAnswer(state, action as GameAction.SubmitAnswer) },
        GameAction.TimeOut::class.java to { state, _ -> handleTimeOut(state) },
        GameAction.AnswerRevealed::class.java to { state, action -> handleAnswerRevealed(state, action as GameAction.AnswerRevealed) },
        GameAction.ShowExplanation::class.java to { state, action -> handleShowExplanation(state, action as GameAction.ShowExplanation) },
        GameAction.DismissOverlay::class.java to { state, action -> handleDismissOverlay(state, action as GameAction.DismissOverlay) },
        GameAction.NextQuestionLoaded::class.java to { state, _ -> handleNextQuestionLoaded(state) },
        GameAction.ToggleMoneyLadder::class.java to { state, action -> handleToggleMoneyLadder(state, action as GameAction.ToggleMoneyLadder) },
        GameAction.ShowConfirmWalkAway::class.java to { state, _ -> handleShowConfirmWalkAway(state) },
        GameAction.ShowConfirmExitGame::class.java to { state, _ -> handleShowConfirmExitGame(state) },
        GameAction.ConfirmWalkAway::class.java to { state, _ -> handleConfirmWalkAway(state) },
        GameAction.UseFiftyFifty::class.java to { state, _ -> handleUseFiftyFifty(state) },
        GameAction.UseAudiencePoll::class.java to { state, _ -> handleUseAudiencePoll(state) },
        GameAction.UseAIAssistant::class.java to { state, _ -> handleUseAIAssistant(state) },
        GameAction.AIAssistantResult::class.java to { state, action -> handleAIAssistantResult(state, action as GameAction.AIAssistantResult) },
        GameAction.AudiencePollResult::class.java to { state, action -> handleAudiencePollResult(state, action as GameAction.AudiencePollResult) },
        GameAction.FiftyFiftyApplied::class.java to { state, action -> handleFiftyFiftyApplied(state, action as GameAction.FiftyFiftyApplied) },
        GameAction.BackToMenu::class.java to { state, _ -> handleBackToMenu(state) },
        GameAction.PlayAgain::class.java to { state, _ -> handlePlayAgain(state) },
        GameAction.ShareResult::class.java to { state, action -> handleShareResult(state, action as GameAction.ShareResult) },
    )

    override fun reduce(state: GameState, action: GameAction): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val handler = handlers[action::class.java]
            ?: error("Unhandled GameAction: ${action::class.simpleName}")
        return handler(state, action)
    }

    // region Game lifecycle

    private fun handleStartGame(
        state: GameState,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val newState = state.copy(
            phase = GamePhase.NotStarted,
            session = CurrentGameSession.empty(),
        )
        return ReduceResult(
            state = newState,
            sideEffects = listOf(
                GameSideEffect.StopTimer,
                GameSideEffect.ClearOverlays,
                GameSideEffect.LogAnalytics(event = AnalyticsEvent.GAME_STARTED),
            ),
            asyncOp = GameAsyncOp.LoadGame,
        )
    }

    private fun handleGameLoaded(
        state: GameState,
        action: GameAction.GameLoaded,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val newState = state.copy(
            phase = GamePhase.Playing,
            session = action.session,
            timePerQuestion = action.timePerQuestion,
        )
        return ReduceResult(
            state = newState,
            sideEffects = listOf(
                GameSideEffect.PlayFeedback(FeedbackType.QUESTION_OPENING),
                GameSideEffect.StartTimer(action.timePerQuestion),
            ),
        )
    }

    // endregion

    // region Answer flow

    private fun handleSubmitAnswer(
        state: GameState,
        action: GameAction.SubmitAnswer,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())

        val newState = state.copy(
            phase = GamePhase.Answered(
                selectedAnswer = action.answer,
                isCorrect = false,
                revealState = AnswerRevealState.PENDING
            )
        )
        return ReduceResult(
            state = newState,
            sideEffects = listOf(
                GameSideEffect.PauseTimer,
                GameSideEffect.PlayFeedback(FeedbackType.ANSWER_SELECTED),
                GameSideEffect.LogAnalytics(AnalyticsEvent.ANSWER_SUBMITTED),
            ),
            asyncOp = GameAsyncOp.ProcessAnswer(action.answer),
        )
    }

    private fun handleTimeOut(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())

        val newState = state.copy(
            phase = GamePhase.Answered(
                selectedAnswer = AnswerProcessor.TIMEOUT_ANSWER,
                isCorrect = false,
                revealState = AnswerRevealState.PENDING
            )
        )
        return ReduceResult(
            state = newState,
            sideEffects = listOf(
                GameSideEffect.StopTimer,
                GameSideEffect.LogAnalytics(AnalyticsEvent.ANSWER_SUBMITTED),
            ),
            asyncOp = GameAsyncOp.ProcessAnswer(AnswerProcessor.TIMEOUT_ANSWER),
        )
    }

    private fun handleAnswerRevealed(
        state: GameState,
        action: GameAction.AnswerRevealed,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val currentPhase = state.phase
        if (currentPhase !is GamePhase.Answered) return ReduceResult(state, emptyList())

        val result = action.result
        val effects = mutableListOf<GameSideEffect>()

        // Update session money if correct
        val updatedSession = if (result.isCorrect) {
            state.session.copy(
                moneyEarned = result.newMoneyEarned,
                guaranteedAmount = result.newGuaranteedAmount,
            )
        } else {
            state.session
        }

        // Feedback
        if (result.isCorrect) {
            effects.add(GameSideEffect.PlayFeedback(FeedbackType.ANSWER_CORRECT))
        } else {
            effects.add(GameSideEffect.PlayFeedback(FeedbackType.ANSWER_WRONG))
            effects.add(GameSideEffect.PlayFeedback(FeedbackType.CORRECT_ANSWER_REVEAL))
        }

        // Milestone check — compare against session's current guaranteed before update
        if (result.isCorrect && result.isSafeHaven && result.newGuaranteedAmount > state.session.guaranteedAmount) {
            effects.add(GameSideEffect.PlayFeedback(FeedbackType.MILESTONE_REACHED))
        }

        val newState = state.copy(
            phase = GamePhase.Answered(
                selectedAnswer = currentPhase.selectedAnswer,
                isCorrect = result.isCorrect,
                revealState = AnswerRevealState.REVEALED
            ),
            session = updatedSession,
        )
        return ReduceResult(
            state = newState,
            sideEffects = effects,
            asyncOp = GameAsyncOp.ShowExplanation(
                isCorrect = result.isCorrect,
                wrongAnswer = if (!result.isCorrect) currentPhase.selectedAnswer else null,
            ),
        )
    }

    private fun handleShowExplanation(
        state: GameState,
        action: GameAction.ShowExplanation,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val overlay = if (action.isCorrect) {
            GameUiOverlay.Explanation(isCorrect = true)
        } else {
            GameUiOverlay.Explanation(isCorrect = false, wrongAnswer = action.wrongAnswer)
        }
        return ReduceResult(
            state = state,
            sideEffects = listOf(GameSideEffect.EnqueueOverlay(overlay)),
        )
    }

    // endregion

    // region Overlay interactions

    private fun handleDismissOverlay(
        state: GameState,
        action: GameAction.DismissOverlay,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        return when (val overlay = action.currentOverlay) {
            is GameUiOverlay.Explanation -> handleDismissExplanation(state, overlay)

            is GameUiOverlay.ConfirmWalkAway,
            is GameUiOverlay.ConfirmExitGame,
            is GameUiOverlay.AudiencePollResults,
            is GameUiOverlay.AIAssistantHint,
            is GameUiOverlay.MoneyLadder,
            is GameUiOverlay.GameEnded,
            is GameUiOverlay.GameVictory -> {
                ReduceResult(
                    state = state,
                    sideEffects = listOf(
                        GameSideEffect.DismissCurrentOverlay,
                        GameSideEffect.ResumeTimer,
                    ),
                )
            }

            GameUiOverlay.None -> ReduceResult(state, emptyList())
        }
    }

    private fun handleDismissExplanation(
        state: GameState,
        overlay: GameUiOverlay.Explanation,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        return if (overlay.isCorrect) {
            ReduceResult(
                state = state,
                sideEffects = listOf(
                    GameSideEffect.DismissCurrentOverlay,
                    GameSideEffect.PlayFeedback(FeedbackType.QUESTION_OPENING_LEVEL_UP),
                ),
                asyncOp = GameAsyncOp.LoadNextQuestion,
            )
        } else {
            val finalAmount = state.session.guaranteedAmount
            val newState = state.copy(phase = GamePhase.GameOver(finalAmount))
            ReduceResult(
                state = newState,
                sideEffects = listOf(
                    GameSideEffect.ClearOverlays,
                    GameSideEffect.StopTimer,
                    GameSideEffect.PlayFeedback(FeedbackType.GAME_OVER),
                    GameSideEffect.EnqueueOverlay(GameUiOverlay.GameEnded(finalAmount)),
                ),
            )
        }
    }

    private fun handleNextQuestionLoaded(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val session = state.session
        if (!session.hasMoreQuestions()) {
            val totalAmount = session.moneyEarned
            val newState = state.copy(phase = GamePhase.Victory(totalAmount))
            return ReduceResult(
                state = newState,
                sideEffects = listOf(
                    GameSideEffect.ClearOverlays,
                    GameSideEffect.StopTimer,
                    GameSideEffect.PlayFeedback(FeedbackType.VICTORY),
                    GameSideEffect.EnqueueOverlay(GameUiOverlay.GameVictory(totalAmount)),
                ),
            )
        }

        val newState = state.copy(
            phase = GamePhase.Playing,
            session = session.copy(
                currentQuestionIndex = session.currentQuestionIndex + 1,
                audiencePollResults = null,
            ),
        )
        return ReduceResult(
            state = newState,
            sideEffects = listOf(GameSideEffect.StartTimer(state.timePerQuestion)),
        )
    }

    private fun handleToggleMoneyLadder(
        state: GameState,
        action: GameAction.ToggleMoneyLadder,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())

        val effects = mutableListOf<GameSideEffect>(GameSideEffect.PlayFeedback(FeedbackType.BUTTON_CLICK))
        if (action.show) {
            effects.add(GameSideEffect.EnqueueOverlay(GameUiOverlay.MoneyLadder))
            effects.add(GameSideEffect.PauseTimer)
        } else {
            effects.add(GameSideEffect.DismissCurrentOverlay)
            effects.add(GameSideEffect.ResumeTimer)
        }
        return ReduceResult(state, effects)
    }

    private fun handleShowConfirmWalkAway(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())

        val session = state.session
        val amount = MoneyCalculator.walkAwayAmount(session.guaranteedAmount, session.moneyEarned)
        if (amount <= 0) return ReduceResult(state, emptyList())

        return ReduceResult(
            state = state,
            sideEffects = listOf(
                GameSideEffect.PlayFeedback(FeedbackType.BUTTON_CLICK),
                GameSideEffect.EnqueueOverlay(GameUiOverlay.ConfirmWalkAway(amount)),
                GameSideEffect.PauseTimer,
            ),
        )
    }

    private fun handleShowConfirmExitGame(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())

        val session = state.session
        val amount = MoneyCalculator.walkAwayAmount(session.guaranteedAmount, session.moneyEarned)

        return ReduceResult(
            state = state,
            sideEffects = listOf(
                GameSideEffect.PlayFeedback(FeedbackType.BUTTON_CLICK),
                GameSideEffect.EnqueueOverlay(GameUiOverlay.ConfirmExitGame(amount)),
                GameSideEffect.PauseTimer,
            ),
        )
    }

    // endregion

    // region Walk away / Confirm

    private fun handleConfirmWalkAway(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val session = state.session
        val amount = MoneyCalculator.walkAwayAmount(session.guaranteedAmount, session.moneyEarned)

        val newState = state.copy(phase = GamePhase.Victory(amount))
        return ReduceResult(
            state = newState,
            sideEffects = listOf(
                GameSideEffect.StopTimer,
                GameSideEffect.ClearOverlays,
                GameSideEffect.PlayFeedback(FeedbackType.WALK_AWAY_CONFIRM),
                GameSideEffect.RecordGameStats(
                    moneyWon = amount,
                    questionCount = session.currentQuestionIndex + 1L,
                ),
                GameSideEffect.PlayFeedback(FeedbackType.VICTORY),
                GameSideEffect.EnqueueOverlay(GameUiOverlay.GameVictory(amount)),
            ),
        )
    }

    // endregion

    // region Lifelines

    private fun handleUseFiftyFifty(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())
        if (!state.session.canUseLifeline(LifelineType.FIFTY_FIFTY)) return ReduceResult(state, emptyList())

        val updatedSession = state.session.withLifelineUsed(LifelineType.FIFTY_FIFTY)
        return ReduceResult(
            state = state.copy(session = updatedSession),
            sideEffects = listOf(
                GameSideEffect.PlayFeedback(FeedbackType.LIFELINE_USED),
                GameSideEffect.LogAnalytics(
                    AnalyticsEvent.LIFELINE_USED,
                    mapOf(AnalyticsEvent.Param.LIFELINE_TYPE to "fifty_fifty")
                ),
            ),
            asyncOp = GameAsyncOp.RequestFiftyFifty,
        )
    }

    private fun handleUseAudiencePoll(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())
        if (!state.session.canUseLifeline(LifelineType.AUDIENCE_POLL)) return ReduceResult(state, emptyList())

        val updatedSession = state.session.withLifelineUsed(LifelineType.AUDIENCE_POLL)
        return ReduceResult(
            state = state.copy(session = updatedSession),
            sideEffects = listOf(
                GameSideEffect.PlayFeedback(FeedbackType.LIFELINE_USED),
                GameSideEffect.PauseTimer,
                GameSideEffect.LogAnalytics(
                    AnalyticsEvent.LIFELINE_USED,
                    mapOf(AnalyticsEvent.Param.LIFELINE_TYPE to "audience_poll")
                ),
            ),
            asyncOp = GameAsyncOp.RequestAudiencePoll,
        )
    }

    private fun handleUseAIAssistant(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (state.phase !is GamePhase.Playing) return ReduceResult(state, emptyList())
        if (!state.session.canUseLifeline(LifelineType.AI_ASSISTANT)) return ReduceResult(state, emptyList())

        val updatedSession = state.session.withLifelineUsed(LifelineType.AI_ASSISTANT)
        return ReduceResult(
            state = state.copy(session = updatedSession),
            sideEffects = listOf(
                GameSideEffect.PlayFeedback(FeedbackType.LIFELINE_USED),
                GameSideEffect.EnqueueOverlay(
                    GameUiOverlay.AIAssistantHint(
                        selectedAnswer = "", hint = "", confidence = 0, isLoading = true
                    )
                ),
                GameSideEffect.PauseTimer,
                GameSideEffect.LogAnalytics(
                    AnalyticsEvent.LIFELINE_USED,
                    mapOf(AnalyticsEvent.Param.LIFELINE_TYPE to "ai_assistant")
                ),
            ),
            asyncOp = GameAsyncOp.RequestAIAssistant,
        )
    }

    private fun handleAIAssistantResult(
        state: GameState,
        action: GameAction.AIAssistantResult,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        return if (action.data != null) {
            ReduceResult(
                state = state,
                sideEffects = listOf(
                    GameSideEffect.EnqueueOverlay(
                        GameUiOverlay.AIAssistantHint(
                            selectedAnswer = action.data.selectedAnswer,
                            hint = action.data.hint,
                            confidence = action.data.confidence,
                            isLoading = false
                        )
                    )
                ),
            )
        } else {
            ReduceResult(
                state = state,
                sideEffects = listOf(
                    GameSideEffect.DismissCurrentOverlay,
                    GameSideEffect.ResumeTimer,
                ),
            )
        }
    }

    private fun handleAudiencePollResult(
        state: GameState,
        action: GameAction.AudiencePollResult,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        if (action.results == null) return ReduceResult(state, emptyList())

        val persistentResults = action.results.toPersistentMap()
        return ReduceResult(
            state = state.copy(
                session = state.session.copy(audiencePollResults = persistentResults)
            ),
            sideEffects = listOf(
                GameSideEffect.EnqueueOverlay(
                    GameUiOverlay.AudiencePollResults(persistentResults)
                )
            ),
        )
    }

    private fun handleFiftyFiftyApplied(
        state: GameState,
        action: GameAction.FiftyFiftyApplied,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        return ReduceResult(state.copy(session = action.updatedSession), emptyList())
    }

    // endregion

    // region Navigation

    private fun handleBackToMenu(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val session = state.session
        val moneyWon = computeMoneyWon(state)
        return ReduceResult(
            state = state,
            sideEffects = listOf(
                GameSideEffect.StopTimer,
                GameSideEffect.RecordGameStats(
                    moneyWon = moneyWon,
                    questionCount = session.currentQuestionIndex + 1L,
                ),
                GameSideEffect.LogAnalytics(AnalyticsEvent.GAME_COMPLETED),
                GameSideEffect.NavigateToMenu,
            ),
        )
    }

    private fun handlePlayAgain(state: GameState): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        val session = state.session
        val moneyWon = computeMoneyWon(state)
        val newState = state.copy(
            phase = GamePhase.NotStarted,
            session = CurrentGameSession.empty(),
        )
        return ReduceResult(
            state = newState,
            sideEffects = listOf(
                GameSideEffect.StopTimer,
                GameSideEffect.RecordGameStats(
                    moneyWon = moneyWon,
                    questionCount = session.currentQuestionIndex + 1L,
                ),
                GameSideEffect.LogAnalytics(AnalyticsEvent.GAME_COMPLETED),
                GameSideEffect.ClearOverlays,
            ),
            asyncOp = GameAsyncOp.LoadGame,
        )
    }

    private fun computeMoneyWon(state: GameState): Long {
        val session = state.session
        return when (state.phase) {
            is GamePhase.Victory -> session.moneyEarned
            is GamePhase.GameOver -> session.guaranteedAmount
            is GamePhase.Playing -> MoneyCalculator.walkAwayAmount(
                session.guaranteedAmount, session.moneyEarned
            )
            else -> session.guaranteedAmount
        }
    }

    private fun handleShareResult(
        state: GameState,
        action: GameAction.ShareResult,
    ): ReduceResult<GameState, GameSideEffect, GameAsyncOp> {
        return ReduceResult(state, listOf(GameSideEffect.ShareText(action.text)))
    }

    // endregion
}
