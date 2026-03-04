package com.creative.aiquiz.domain.manage.user

import androidx.compose.runtime.Stable
import com.creative.aiquiz.domain.level.Rank

@Stable
data class UserProfile(
    val name: String,
    val level: Long,
    val currentExp: Long,
    val percentage: Float,
    val rank: Rank,
    val totalGamesPlayed: Long,
    val totalQuestionCount: Long,
    val totalMoneyWon: Long,
    val avatarUrl: String
) {
    companion object {
        fun createDefault(): UserProfile {
            return UserProfile(
                name = "0XFF",
                level = 1,
                currentExp = 0L,
                percentage = 0F,
                rank = Rank.NOVICE,
                totalGamesPlayed = 0,
                totalQuestionCount = 0,
                totalMoneyWon = 0,
                avatarUrl = ""
            )
        }
    }
}