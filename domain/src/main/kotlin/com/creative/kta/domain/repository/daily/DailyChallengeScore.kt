package com.creative.kta.domain.repository.daily

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DailyChallengeScore(
    @SerialName("id") val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("date_key") val dateKey: String = "",
    @SerialName("score") val score: Long = 0L,
    @SerialName("questions_correct") val questionsCorrect: Int = 0,
    @SerialName("completed_at") val completedAt: String = "",
    @SerialName("user_name") val userName: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
)
