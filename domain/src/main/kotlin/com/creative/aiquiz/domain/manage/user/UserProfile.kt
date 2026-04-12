package com.creative.aiquiz.domain.manage.user

import androidx.compose.runtime.Stable
import com.creative.aiquiz.core.config.LevelConfig
import com.creative.aiquiz.domain.level.Rank

@Stable
data class UserProfile(
    val name: String,
    val level: Long,
    val currentExp: Long,
    val totalGamesPlayed: Long,
    val totalQuestionCount: Long,
    val totalMoneyWon: Long,
    val avatarUrl: String
) {
    val percentage: Float = LevelConfig.getExpRequiredForLevel(level).let { expForNext ->
        if (expForNext == Long.MAX_VALUE) 1f
        else (currentExp / expForNext.toFloat()).coerceIn(0f, 1f)
    }

    val rank: Rank = Rank.fromLevel(level)

    companion object {
        fun createDefault(): UserProfile {
            return UserProfile(
                name = "0XFF",
                level = 1,
                currentExp = 0L,
                totalGamesPlayed = 0,
                totalQuestionCount = 0,
                totalMoneyWon = 0,
                avatarUrl = ""
            )
        }
    }
}