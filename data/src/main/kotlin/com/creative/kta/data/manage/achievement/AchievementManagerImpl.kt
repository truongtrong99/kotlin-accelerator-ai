package com.creative.kta.data.manage.achievement

import com.creative.kta.domain.manage.achievement.ALL_ACHIEVEMENTS
import com.creative.kta.domain.manage.achievement.AchievementDefinition
import com.creative.kta.domain.manage.achievement.AchievementManager
import com.creative.kta.domain.manage.achievement.AchievementStatus
import com.creative.kta.domain.manage.achievement.GameResult
import com.creative.kta.domain.repository.achievement.AchievementRepository
import com.creative.kta.domain.repository.daily.DailyChallengeRepository
import com.creative.kta.domain.repository.history.GameHistoryRepository
import timber.log.Timber

class AchievementManagerImpl(
    private val achievementRepository: AchievementRepository,
    private val gameHistoryRepository: GameHistoryRepository,
    private val dailyChallengeRepository: DailyChallengeRepository,
) : AchievementManager {

    override suspend fun checkAndUnlock(result: GameResult): List<AchievementDefinition> {
        val unlockedIds = achievementRepository.getUnlockedIds()
        val candidates = ALL_ACHIEVEMENTS.filter { it.id !in unlockedIds }

        val newlyUnlocked = candidates.filter { definition ->
            try {
                definition.criteria(result, gameHistoryRepository, dailyChallengeRepository)
            } catch (e: Exception) {
                Timber.w(e, "Achievement criteria failed for id=${definition.id}")
                false
            }
        }

        if (newlyUnlocked.isNotEmpty()) {
            achievementRepository.unlockAchievements(newlyUnlocked.map { it.id })
        }

        return newlyUnlocked
    }

    override suspend fun getAllWithStatus(): List<AchievementStatus> {
        val unlockedIds = achievementRepository.getUnlockedIds()
        return ALL_ACHIEVEMENTS.map { definition ->
            val isUnlocked = definition.id in unlockedIds
            val unlockedAt = if (isUnlocked) {
                achievementRepository.getUnlockTimestamp(definition.id)
            } else {
                null
            }
            AchievementStatus(
                definition = definition,
                isUnlocked = isUnlocked,
                unlockedAt = unlockedAt,
            )
        }
    }
}
