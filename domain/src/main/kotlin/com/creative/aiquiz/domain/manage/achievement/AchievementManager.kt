package com.creative.aiquiz.domain.manage.achievement

data class AchievementStatus(
    val definition: AchievementDefinition,
    val isUnlocked: Boolean,
    val unlockedAt: Long? = null,
)

interface AchievementManager {
    suspend fun checkAndUnlock(result: GameResult): List<AchievementDefinition>
    suspend fun getAllWithStatus(): List<AchievementStatus>
}
