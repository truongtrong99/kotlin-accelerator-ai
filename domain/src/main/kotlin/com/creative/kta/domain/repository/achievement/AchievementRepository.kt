package com.creative.kta.domain.repository.achievement

import kotlinx.coroutines.flow.Flow

interface AchievementRepository {
    suspend fun getUnlockedIds(): Set<String>
    suspend fun unlockAchievements(ids: List<String>)
    suspend fun getUnlockTimestamp(id: String): Long?
    fun observeUnlockedIds(): Flow<Set<String>>
}
