package com.creative.aiquiz.ui.launcher.game.dialog.content

/**
 * Content for Watch Ad to Continue dialog.
 * Offers option to watch ad and continue playing after wrong answer.
 */
data class WatchAdContent(
    val title: String,
    val message: String,
    val buttonText: String,
    val timeout: Long
) {
    companion object {
        val sample = WatchAdContent(
            title = "Continue Playing?",
            message = "Watch a short ad to get another chance!",
            buttonText = "Watch Ad",
            timeout = 10000L
        )
    }
}
