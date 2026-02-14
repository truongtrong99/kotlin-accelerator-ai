package com.creative.aiquiz.data.service.config

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameConfig(
    @SerialName("timer_duration_seconds")
    val timerDurationSeconds: Int = 30,
    @SerialName("max_questions_per_game")
    val maxQuestionsPerGame: Int = 10,
    @SerialName("watch_ad_count")
    val watchAdCount: Int = 1
) {
    val timerDurationMs: Long get() = timerDurationSeconds * 1000L
}
