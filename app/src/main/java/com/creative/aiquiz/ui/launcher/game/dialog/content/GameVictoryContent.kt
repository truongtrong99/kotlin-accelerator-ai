package com.creative.aiquiz.ui.launcher.game.dialog.content

/**
 * Content for Game Victory dialog.
 * Shows winning amount and affirmation message.
 */
data class GameVictoryContent(
    val earnedAmount: String,
    val affirmationMessage: String
) {
    companion object {
        val sample = GameVictoryContent(
            earnedAmount = "$1,000,000",
            affirmationMessage = "Congratulations! You're a millionaire!"
        )
    }
}
