package com.creative.aiquiz.ui.launcher.game.dialog

import androidx.compose.runtime.Composable
import com.creative.aiquiz.ui.launcher.popup.ai_assistant.AIAssistantDialog
import com.creative.aiquiz.ui.launcher.popup.ai_explan.AIExplanationDialog
import com.creative.aiquiz.ui.launcher.popup.confirm_exit_game.ConfirmExitGameDialog
import com.creative.aiquiz.ui.launcher.popup.confirm_walkaway.ConfirmWalkAwayDialog
import com.creative.aiquiz.ui.launcher.popup.game_ended.GameEndedDialog
import com.creative.aiquiz.ui.launcher.popup.game_victory.GameVictoryDialog
import com.creative.aiquiz.ui.launcher.popup.money_ladder.MoneyLadderDialog
import com.creative.aiquiz.ui.launcher.popup.watchad.WatchAdDialog
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi

/**
 * Single composable host for all game dialogs.
 * Each dialog handles its own visibility based on nullable content.
 * Uses safe cast pattern to extract content from GameDialog variants.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun GameDialogHost(
    dialog: GameDialog,
    hazeState: HazeState,
    listener: GameDialogListener
) {
    AIAssistantDialog(
        content = (dialog as? GameDialog.AIAssistant)?.content,
        hazeState = hazeState,
        onDismiss = listener::onDismissDialog
    )

    AIExplanationDialog(
        content = (dialog as? GameDialog.AIExplanation)?.content,
        hazeState = hazeState,
        onDismiss = listener::onDismissDialog
    )

    GameEndedDialog(
        content = (dialog as? GameDialog.GameEnded)?.content,
        hazeState = hazeState,
        onPlayAgain = listener::onPlayAgain,
        onBackToMenu = listener::onBackToMenu
    )

    GameVictoryDialog(
        content = (dialog as? GameDialog.GameVictory)?.content,
        hazeState = hazeState,
        onPlayAgain = listener::onPlayAgain,
        onBackToMenu = listener::onBackToMenu
    )

    MoneyLadderDialog(
        content = (dialog as? GameDialog.MoneyLadder)?.content,
        hazeState = hazeState,
        onDismiss = listener::onDismissDialog
    )

    ConfirmWalkAwayDialog(
        content = (dialog as? GameDialog.ConfirmWalkAway)?.content,
        hazeState = hazeState,
        onConfirm = listener::onConfirmWalkAway,
        onCancel = listener::onDismissDialog
    )

    ConfirmExitGameDialog(
        content = (dialog as? GameDialog.ConfirmExitGame)?.content,
        hazeState = hazeState,
        onConfirm = listener::onBackToMenu,
        onCancel = listener::onDismissDialog
    )

    WatchAdDialog(
        content = (dialog as? GameDialog.WatchAd)?.content,
        hazeState = hazeState,
        onWatchAd = listener::onWatchAd,
        onTimeout = listener::onWatchAdTimeout
    )
}
