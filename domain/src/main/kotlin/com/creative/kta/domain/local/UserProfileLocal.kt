package com.creative.kta.domain.local

data class UserProfileLocal(
    val name: String,
    val level: Long,
    val currentExp: Long,
    val totalGamesPlayed: Long,
    val totalQuestionCount: Long,
    val totalMoneyWon: Long,
    val avatarUrl: String
)
