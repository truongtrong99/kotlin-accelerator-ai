package com.creative.aiquiz.data.local

import kotlinx.coroutines.flow.Flow

interface LocalDataManager {
    val userProfile: Flow<UserProfileLocal>
    val userSetting: Flow<UserSettingLocal>

    suspend fun addGameStats(moneyWon: Long, questionCount: Long): Result<Boolean>
    suspend fun saveUserProfile(profile: UserProfileLocal)
    suspend fun clearUserProfile()
    suspend fun saveUserSetting(setting: UserSettingLocal)
}
