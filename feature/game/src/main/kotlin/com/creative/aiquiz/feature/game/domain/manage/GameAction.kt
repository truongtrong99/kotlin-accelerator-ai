package com.creative.aiquiz.feature.game.domain.manage

import dev.drekt.core.DreAction

/**
 * All possible actions that can be dispatched to [GameStateMachine].
 * User actions, system events, and internal callbacks from side effect handlers.
 */
sealed interface GameAction : DreAction {

    // region User actions

    data object StartGame : GameAction
    data class SubmitAnswer(val answer: String) : GameAction
    data class DismissOverlay(val currentOverlay: GameUiOverlay) : GameAction
    data class ToggleMoneyLadder(val show: Boolean) : GameAction
    data object ShowConfirmWalkAway : GameAction
    data object ShowConfirmExitGame : GameAction
    data object ConfirmWalkAway : GameAction
    data object BackToMenu : GameAction
    data object PlayAgain : GameAction
    data class ShareResult(val text: String) : GameAction

    // endregion

    // region Lifeline actions

    data object UseFiftyFifty : GameAction
    data object UseAudiencePoll : GameAction
    data object UseAIAssistant : GameAction

    // endregion

    // region System actions

    data object TimeOut : GameAction

    // endregion

    // region Internal actions (dispatched by side effect handlers)

    data class GameLoaded(
        val session: CurrentGameSession,
        val timePerQuestion: Long,
    ) : GameAction

    data class AnswerRevealed(val result: AnswerProcessor.AnswerResult) : GameAction

    data class ShowExplanation(val isCorrect: Boolean, val wrongAnswer: String?) : GameAction

    data class AIAssistantResult(val data: AIAssistantData?) : GameAction

    data class AudiencePollResult(val results: Map<String, Float>?) : GameAction

    data class FiftyFiftyApplied(val updatedSession: CurrentGameSession) : GameAction

    data object NextQuestionLoaded : GameAction

    // endregion
}
