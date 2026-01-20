package com.creative.aiquiz.biz.manage.user

import com.creative.aiquiz.biz.level.LevelConfig
import com.creative.aiquiz.biz.level.Rank
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import com.creative.aiquiz.biz.manage.local.UserProfileLocal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class UserProfileManagerImpl(
    private val dataStore: LocalDataManager
) : UserProfileManager {
    override val userProfile: Flow<UserProfile> = dataStore.userProfile.map { it.toUserProfile() }

    override suspend fun addGameStats(moneyWon: Long, questionCount: Long) = dataStore.addGameStats(moneyWon, questionCount)

    override suspend fun resetToGuestDefaults() = dataStore.clearUserProfile()

    private fun UserProfileLocal.toUserProfile(): UserProfile {
        val expForNext = LevelConfig.getExpRequiredForLevel(this.level)
        val percentage = if (expForNext == Long.MAX_VALUE) 1f else this.currentExp / expForNext.toFloat()
        return UserProfile(
            name = this.name,
            level = this.level,
            currentExp = this.currentExp,
            percentage = percentage.coerceIn(0f, 1f),
            rank = Rank.fromLevel(this.level),
            totalGamesPlayed = this.totalGamesPlayed,
            totalQuestionCount = this.totalQuestionCount,
            totalMoneyWon = this.totalMoneyWon,
            avatarUrl = this.avatarUrl
        )
    }
}
