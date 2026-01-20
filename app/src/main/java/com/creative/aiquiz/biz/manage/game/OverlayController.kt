package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.util.MoneyCalculator
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber

/**
 * Manages UI overlay state transitions.
 *
 * Timer-pausing overlays: MoneyLadder, ConfirmWalkAway, ConfirmExitGame.
 * Post-answer overlays (Explanation, WatchAdPrompt) don't affect timer.
 *
 * @see OverlayQueueManager for FIFO queue behavior
 * @see UIOverlay for overlay types
 */
class OverlayController(
    private val queueManager: OverlayQueueManager
) {
    companion object {
        private const val TAG = "OverlayController"
    }

    /** Result of overlay transition with timer action. */
    data class OverlayTransitionResult(
        val timerAction: TimerAction = TimerAction.NONE
    )

    enum class TimerAction {
        PAUSE,
        RESUME,
        NONE
    }

    /** Current overlay from queue (for UI observation). */
    val currentOverlay: StateFlow<UIOverlay> = queueManager.currentOverlay

    /** Show money ladder overlay. Only allowed during Playing phase. */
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

    /** Show walk away confirmation. Amount = max(guaranteed, earned). */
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

    /** Show exit game confirmation. */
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

    /** Show explanation overlay. Clears queue first (backward compat with GameManagerImpl). */
    fun showExplanation(isCorrect: Boolean, wrongAnswer: String? = null): OverlayTransitionResult {
        // Clear queue for backward compatibility - GameManagerImpl manages _uiOverlay directly
        queueManager.clear()
        val overlay = UIOverlay.Explanation(isCorrect, wrongAnswer)
        queueManager.enqueue(overlay)
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    /** Show watch ad prompt. Clears queue first (backward compat with GameManagerImpl). */
    fun showWatchAdPrompt(): OverlayTransitionResult {
        // Clear queue for backward compatibility - GameManagerImpl manages _uiOverlay directly
        queueManager.clear()
        queueManager.enqueue(UIOverlay.WatchAdPrompt)
        return OverlayTransitionResult(
            timerAction = TimerAction.PAUSE
        )
    }

    /** Show audience poll results overlay with poll data. */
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

    /** Show AI assistant hint overlay with hint data. */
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
            timerAction = TimerAction.NONE
        )
    }

    /** Dismiss current overlay (generic). */
    fun dismissCurrent(): OverlayTransitionResult {
        queueManager.dismissCurrent()
        val nextOverlay = queueManager.currentOverlay.value
        return OverlayTransitionResult(
            timerAction = if (nextOverlay is UIOverlay.None) TimerAction.RESUME else TimerAction.PAUSE
        )
    }

    /** Clear all overlays from queue. Resumes timer. */
    fun clear(): OverlayTransitionResult {
        queueManager.clear()
        return OverlayTransitionResult(
            timerAction = TimerAction.RESUME
        )
    }
}
