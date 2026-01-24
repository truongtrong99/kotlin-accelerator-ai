package com.creative.aiquiz.data.service.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SupabaseUser(
    @SerialName("id")
    val id: String,

    @SerialName("auth_uuid")
    val authUuid: String,

    @SerialName("name")
    val name: String,

    @SerialName("avatar_url")
    val avatarUrl: String?,

    @SerialName("level")
    val level: Int,

    @SerialName("current_exp")
    val currentExp: Int,

    @SerialName("total_games_played")
    val totalGamesPlayed: Int,

    @SerialName("total_question_count")
    val totalQuestionCount: Int,

    @SerialName("total_money_won")
    val totalMoneyWon: Long,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)
