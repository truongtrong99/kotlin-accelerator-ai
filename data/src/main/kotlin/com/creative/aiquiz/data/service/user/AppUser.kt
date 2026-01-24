package com.creative.aiquiz.data.service.user

data class AppUser(
    val uuid: String,
    val name: String,
    val avatarUrl: String,
    val level: Int,
    val currentExp: Int,
    val totalGamesPlayed: Int,
    val totalQuestionCount: Int,
    val totalMoneyWon: Long,
)

fun SupabaseUser.toAppUser() = AppUser(
    uuid = authUuid,
    name = name,
    avatarUrl = avatarUrl.orEmpty(),
    level = level,
    currentExp = currentExp,
    totalGamesPlayed = totalGamesPlayed,
    totalQuestionCount = totalQuestionCount,
    totalMoneyWon = totalMoneyWon,
)
