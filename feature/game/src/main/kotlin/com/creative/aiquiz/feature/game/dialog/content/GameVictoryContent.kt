package com.creative.aiquiz.feature.game.dialog.content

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
