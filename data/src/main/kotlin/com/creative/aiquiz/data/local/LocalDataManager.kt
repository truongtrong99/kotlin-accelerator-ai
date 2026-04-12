package com.creative.aiquiz.data.local

import kotlinx.coroutines.flow.Flow

interface LocalDataManager {
    val userProfile: Flow<UserProfileLocal>
    val userSetting: Flow<UserSettingLocal>
    val onboardingCompleted: Flow<Boolean>

    suspend fun addGameStats(moneyWon: Long, questionCount: Long): Result<Boolean>
    suspend fun saveUserProfile(profile: UserProfileLocal)
    suspend fun updateDisplayInfo(name: String, avatarUrl: String)
    suspend fun clearUserProfile()
    suspend fun saveUserSetting(setting: UserSettingLocal)
    suspend fun setOnboardingCompleted()
}
