package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.feature.game.domain.manage.GameOverlayQueueManager
import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import com.creative.aiquiz.feature.game.domain.manage.GameUiOverlay
import dev.drekt.core.SideEffectHandler

/**
 * Handles overlay side effects by directly managing the queue.
 * Phase validation is already done in [GameStateMachine] reducer —
 * this handler executes enqueue/dismiss/clear commands with queue-aware semantics.
 */
class OverlaySideEffectHandler(
    private val queueManager: GameOverlayQueueManager,
) : SideEffectHandler<GameSideEffect> {

    override suspend fun handle(effect: GameSideEffect) {
        when (effect) {
            is GameSideEffect.EnqueueOverlay -> enqueueOverlay(effect.overlay)
            GameSideEffect.DismissCurrentOverlay -> queueManager.dismissCurrent()
            GameSideEffect.ClearOverlays -> queueManager.clear()
            else -> Unit
        }
    }

    private fun enqueueOverlay(overlay: GameUiOverlay) {
        when (overlay) {
            // Explanation must clear any stale overlays (e.g. leftover AI hint)
            is GameUiOverlay.Explanation -> {
                queueManager.clear()
                queueManager.enqueue(overlay)
            }
            // Non-loading AI hint replaces the loading placeholder
            is GameUiOverlay.AIAssistantHint if !overlay.isLoading -> {
                queueManager.replaceCurrentIfLoading(overlay)
            }
            else -> queueManager.enqueue(overlay)
        }
    }
}
