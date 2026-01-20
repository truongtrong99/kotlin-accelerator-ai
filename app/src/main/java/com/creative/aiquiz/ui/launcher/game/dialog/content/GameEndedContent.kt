package com.creative.aiquiz.ui.launcher.game.dialog.content

/**
 * Content for Game Ended (game over) dialog.
 * Shows final earned amount and navigation options.
 */
data class GameEndedContent(
    val title: String,
    val subtitle: String,
    val earnedAmount: String,
    val playAgainButtonText: String,
    val backToMenuButtonText: String
) {
    companion object {
        val sample = GameEndedContent(
            title = "Game Over",
            subtitle = "Better luck next time!",
            earnedAmount = "$32,000",
            playAgainButtonText = "Play Again",
            backToMenuButtonText = "Back to Menu"
        )
    }
}
