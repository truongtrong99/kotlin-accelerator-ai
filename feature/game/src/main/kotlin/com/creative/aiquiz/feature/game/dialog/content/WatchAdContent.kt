package com.creative.aiquiz.feature.game.dialog.content

import androidx.compose.runtime.Immutable

@Immutable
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
