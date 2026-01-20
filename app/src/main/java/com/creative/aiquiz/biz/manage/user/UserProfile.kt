package com.creative.aiquiz.biz.manage.user

import com.creative.aiquiz.biz.level.Rank

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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