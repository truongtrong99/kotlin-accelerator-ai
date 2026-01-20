package com.creative.aiquiz.biz.service.user

import com.creative.aiquiz.biz.manage.local.UserProfileLocal
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpsertUserRequest(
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
)

fun UserProfileLocal.toUpsertUserRequest(authUuid: String) = UpsertUserRequest(
    authUuid = authUuid,
    name = this.name,
    avatarUrl = this.avatarUrl,
    level = this.level.toInt(),
    currentExp = this.currentExp.toInt(),
    totalGamesPlayed = this.totalGamesPlayed.toInt(),
    totalQuestionCount = this.totalQuestionCount.toInt(),
    totalMoneyWon = this.totalMoneyWon,
)