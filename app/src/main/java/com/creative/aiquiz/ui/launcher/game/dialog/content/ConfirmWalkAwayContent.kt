package com.creative.aiquiz.ui.launcher.game.dialog.content

/**
 * Content for Confirm Walk Away dialog.
 * Requires slide-to-confirm gesture to take current winnings.
 */
data class ConfirmWalkAwayContent(
    val title: String,
    val message: String,
    val currentAmount: String,
    val slideToConfirmText: String,
    val successText: String,
    val continueButtonText: String
) {
    companion object {
        val sample = ConfirmWalkAwayContent(
            title = "Walk Away?",
            message = "Are you sure you want to take your winnings and leave?",
            currentAmount = "$64,000",
            slideToConfirmText = "Slide to confirm",
            successText = "Confirmed!",
            continueButtonText = "Continue Playing"
        )
    }
}
