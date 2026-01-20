package com.creative.aiquiz.biz.manage.user

import kotlinx.coroutines.flow.Flow

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface UserProfileManager {
    val userProfile: Flow<UserProfile>
    suspend fun addGameStats(moneyWon: Long, questionCount: Long): Result<Boolean>
    suspend fun resetToGuestDefaults()
}
