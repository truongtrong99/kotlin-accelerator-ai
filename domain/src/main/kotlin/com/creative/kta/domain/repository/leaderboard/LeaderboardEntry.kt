package com.creative.kta.domain.repository.leaderboard

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LeaderboardEntry(
    @SerialName("rank")
    val rank: Long,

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

    @SerialName("total_money_won")
    val totalMoneyWon: Long,

    @SerialName("total_games_played")
    val totalGamesPlayed: Int
)
