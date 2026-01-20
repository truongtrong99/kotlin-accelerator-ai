package com.creative.aiquiz.ui.launcher.game.dialog

import com.creative.aiquiz.ui.launcher.game.dialog.content.AIAssistantContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.AIExplanationContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.ConfirmExitGameContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.ConfirmWalkAwayContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.GameEndedContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.GameVictoryContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.WatchAdContent

/**
 * Represents the currently visible dialog in the Game screen.
 * Single source of truth - dialog visibility and content in one place.
 *
 * ## Usage
 * ```kotlin
 * when (val dialog = uiState.dialog) {
 *     is GameDialog.Hidden -> { /* no-op */ }
 *     is GameDialog.AIAssistant -> AIAssistantDialog(dialog.content, ...)
 *     // exhaustive - compiler enforces all cases
 * }
 * ```
 */

sealed interface GameDialog {
    /** No dialog shown */
    data object Hidden : GameDialog

    /** AI Assistant hint dialog */
    data class AIAssistant(val content: AIAssistantContent) : GameDialog

    /** AI Explanation dialog (correct/wrong answer) */
    data class AIExplanation(val content: AIExplanationContent) : GameDialog

    /** Game ended (game over) dialog */
    data class GameEnded(val content: GameEndedContent) : GameDialog

    /** Game victory dialog */
    data class GameVictory(val content: GameVictoryContent) : GameDialog

    /** Money ladder overlay */
    data class MoneyLadder(val content: MoneyLadderContent) : GameDialog

    /** Confirm walk away dialog */
    data class ConfirmWalkAway(val content: ConfirmWalkAwayContent) : GameDialog

    /** Confirm exit game dialog */
    data class ConfirmExitGame(val content: ConfirmExitGameContent) : GameDialog

    /** Watch ad to continue dialog */
    data class WatchAd(val content: WatchAdContent) : GameDialog
}
