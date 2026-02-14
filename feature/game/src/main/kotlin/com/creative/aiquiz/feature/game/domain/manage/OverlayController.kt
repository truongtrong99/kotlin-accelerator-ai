package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.feature.game.domain.util.MoneyCalculator
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber

class OverlayController(
    private val queueManager: OverlayQueueManager
) {
    companion object {
        private const val TAG = "OverlayController"
    }

    data class OverlayTransitionResult(
        val timerAction: TimerAction = TimerAction.NONE
    )

    enum class TimerAction {
        PAUSE,
        RESUME,
        NONE
    }

    val currentOverlay: StateFlow<UIOverlay> = queueManager.currentOverlay

    fun showMoneyLadder(currentPhase: GamePhase): OverlayTransitionResult? {
        if (currentPhase !is GamePhase.Playing) {
            Timber.tag(TAG).w("showMoneyLadder: not in Playing phase")
            return null
        }

        queueManager.enqueue(UIOverlay.MoneyLadder)
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    fun showConfirmWalkAway(
        currentPhase: GamePhase,
        guaranteedAmount: Long,
        moneyEarned: Long
    ): OverlayTransitionResult? {
        val amount = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)
        if (amount <= 0) {
            Timber.tag(TAG).w("showConfirmWalkAway: no money to walk away with")
            return null
        }
        if (currentPhase !is GamePhase.Playing) {
            Timber.tag(TAG).w("showConfirmWalkAway: not in Playing phase")
            return null
        }

        queueManager.enqueue(UIOverlay.ConfirmWalkAway(amount))
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    fun showConfirmExitGame(
        currentPhase: GamePhase,
        guaranteedAmount: Long,
        moneyEarned: Long
    ): OverlayTransitionResult? {
        if (currentPhase !is GamePhase.Playing) {
            Timber.tag(TAG).w("showConfirmExitGame: not in Playing phase")
            return null
        }
        val amount = MoneyCalculator.walkAwayAmount(guaranteedAmount, moneyEarned)
        if (amount < 0) {
            Timber.tag(TAG).w("showConfirmExitGame: invalid exit amount")
            return null
        }
        val newOverlay = UIOverlay.ConfirmExitGame(amount)
        queueManager.enqueue(newOverlay)
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    fun showExplanation(isCorrect: Boolean, wrongAnswer: String? = null): OverlayTransitionResult {
        // Clear queue for backward compatibility - GameManagerImpl manages _uiOverlay directly
        queueManager.clear()
        val overlay = UIOverlay.Explanation(isCorrect, wrongAnswer)
        queueManager.enqueue(overlay)
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    fun showWatchAdPrompt(): OverlayTransitionResult {

        queueManager.clear()
        queueManager.enqueue(UIOverlay.WatchAdPrompt)
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    fun showAudiencePollResults(
        currentPhase: GamePhase,
        results: Map<String, Float>
    ): OverlayTransitionResult? {
        if (currentPhase !is GamePhase.Playing) {
            return null
        }
        queueManager.enqueue(UIOverlay.AudiencePollResults(results))
        return OverlayTransitionResult(
            timerAction = TimerAction.NONE
        )
    }

    fun showAIAssistantHint(
        currentPhase: GamePhase,
        selectedAnswer: String,
        hint: String,
        confidence: Int
    ): OverlayTransitionResult? {
        if (currentPhase !is GamePhase.Playing) {
            return null
        }
        queueManager.enqueue(UIOverlay.AIAssistantHint(selectedAnswer, hint, confidence))
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    fun showAIAssistantLoading(currentPhase: GamePhase): OverlayTransitionResult? {
        if (currentPhase !is GamePhase.Playing) return null
        queueManager.enqueue(
            UIOverlay.AIAssistantHint(
                selectedAnswer = "",
                hint = "",
                confidence = 0,
                isLoading = true
            )
        )
        return OverlayTransitionResult(TimerAction.PAUSE)
    }

    fun updateAIAssistantHint(
        selectedAnswer: String,
        hint: String,
        confidence: Int
    ) {

        queueManager.replaceCurrentIfLoading(
            UIOverlay.AIAssistantHint(
                selectedAnswer = selectedAnswer,
                hint = hint,
                confidence = confidence,
                isLoading = false
            )
        )
    }

    fun dismissCurrent(): OverlayTransitionResult {
        queueManager.dismissCurrent()
        val nextOverlay = queueManager.currentOverlay.value
        return OverlayTransitionResult(
            timerAction = if (nextOverlay is UIOverlay.None) TimerAction.RESUME else TimerAction.PAUSE
        )
    }

    fun clear(): OverlayTransitionResult {
        queueManager.clear()
        return OverlayTransitionResult(
            timerAction = TimerAction.RESUME
        )
    }
}
