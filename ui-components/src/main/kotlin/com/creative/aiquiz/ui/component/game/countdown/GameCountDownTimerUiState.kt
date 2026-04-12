package com.creative.aiquiz.ui.component.game.countdown

import androidx.compose.runtime.Immutable

@Immutable
data class GameCountDownTimerUiState(
    val totalTime: Long,
    val remainingTime: Long,
) {
    val progress: Float
        get() = if (totalTime == 0L) 0f else (remainingTime.toFloat() / totalTime.toFloat())

    val formattedTime: String
        get() {
            val totalSeconds = (remainingTime / 1000).toInt()
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return "%02d:%02d".format(minutes, seconds)
        }
}