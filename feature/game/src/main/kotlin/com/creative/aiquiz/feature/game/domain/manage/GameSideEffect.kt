package com.creative.aiquiz.feature.game.domain.manage

import dev.drekt.core.DreEffect

/**
 * Side effects emitted by [GameStateMachine] reducer.
 * Consumed by [SideEffectHandler] implementations.
 */
sealed interface GameSideEffect : DreEffect {

    // region Timer

    data class StartTimer(val durationMs: Long) : GameSideEffect
    data object PauseTimer : GameSideEffect
    data object ResumeTimer : GameSideEffect
    data object StopTimer : GameSideEffect

    // endregion

    // region Game Stats (fire-and-forget)

    data class RecordGameStats(val moneyWon: Long, val questionCount: Long) : GameSideEffect

    // endregion

    // region Feedback

    data class PlayFeedback(val type: FeedbackType) : GameSideEffect

    // endregion

    // region Analytics

    data class LogAnalytics(
        val event: String,
        val params: Map<String, String> = emptyMap(),
    ) : GameSideEffect

    // endregion

    // region Navigation

    data object NavigateToMenu : GameSideEffect
    data class ShareText(val text: String) : GameSideEffect

    // endregion

    // region Overlay

    data class EnqueueOverlay(val overlay: GameUiOverlay) : GameSideEffect
    data object DismissCurrentOverlay : GameSideEffect
    data object ClearOverlays : GameSideEffect

    // endregion
}
