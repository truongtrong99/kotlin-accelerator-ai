package com.creative.aiquiz.ui.launcher.game.dialog.content

/**
 * Content for Confirm Exit Game dialog.
 * Shows guaranteed amount when exiting mid-game.
 */
data class ConfirmExitGameContent(
    val title: String,
    val message: String,
    val guaranteedAmount: String,
    val confirmButtonText: String,
    val cancelButtonText: String
) {
    companion object {
        val sample = ConfirmExitGameContent(
            title = "Exit Game?",
            message = "If you exit now, you will keep your guaranteed amount.",
            guaranteedAmount = "$1,000",
            confirmButtonText = "Exit",
            cancelButtonText = "Cancel"
        )
    }
}
