package com.creative.aiquiz.domain.manage.user

import kotlinx.coroutines.flow.Flow

interface UserProfileManager {
    val userProfile: Flow<UserProfile>
    suspend fun addGameStats(moneyWon: Long, questionCount: Long): Result<Boolean>
    suspend fun updateDisplayInfo(name: String, avatarUrl: String)
    suspend fun resetToGuestDefaults()
}
