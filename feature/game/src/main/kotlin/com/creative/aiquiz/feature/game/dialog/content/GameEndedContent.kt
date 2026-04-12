package com.creative.aiquiz.feature.game.dialog.content

import androidx.compose.runtime.Immutable

@Immutable
data class GameEndedContent(
    val title: String,
    val subtitle: String,
    val earnedAmount: String,
    val playAgainButtonText: String,
    val backToMenuButtonText: String,
    val showUpsell: Boolean = false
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
