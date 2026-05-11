package com.creative.kta.data.manage.user

import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.local.UserProfileLocal
import com.creative.kta.domain.manage.user.UserProfile
import com.creative.kta.domain.manage.user.UserProfileManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserProfileManagerImpl(
    private val dataStore: LocalDataManager
) : UserProfileManager {
    override val userProfile: Flow<UserProfile> = dataStore.userProfile.map { it.toUserProfile() }

    override suspend fun addGameStats(moneyWon: Long, questionCount: Long) = dataStore.addGameStats(moneyWon, questionCount)

    override suspend fun updateDisplayInfo(name: String, avatarUrl: String) = dataStore.updateDisplayInfo(name, avatarUrl)

    override suspend fun resetToGuestDefaults() = dataStore.clearUserProfile()

    private fun UserProfileLocal.toUserProfile(): UserProfile {
        return UserProfile(
            name = this.name,
            level = this.level,
            currentExp = this.currentExp,
            totalGamesPlayed = this.totalGamesPlayed,
            totalQuestionCount = this.totalQuestionCount,
            totalMoneyWon = this.totalMoneyWon,
            avatarUrl = this.avatarUrl
        )
    }
}
