package com.creative.aiquiz.biz.manage.local

import kotlinx.coroutines.flow.Flow

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface LocalDataManager {
    val userProfile: Flow<UserProfileLocal>
    val userSetting: Flow<UserSettingLocal>

    suspend fun addGameStats(moneyWon: Long, questionCount: Long): Result<Boolean>
    suspend fun saveUserProfile(profile: UserProfileLocal)
    suspend fun clearUserProfile()
    suspend fun saveUserSetting(setting: UserSettingLocal)
}
