package com.creative.aiquiz.feature.game.domain.manage

data class TimerData(
    val timeRemaining: Long, // in milliseconds
    val totalTime: Long
) {
    companion object {

        fun empty() = TimerData(timeRemaining = 0L, totalTime = 0L)
    }

    fun isInitialized() = totalTime > 0L
}
