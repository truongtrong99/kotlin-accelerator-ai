package com.creative.kta.domain.usecase.achievement

import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.manage.achievement.AchievementDefinition
import com.creative.kta.domain.manage.achievement.AchievementManager
import com.creative.kta.domain.manage.achievement.GameResult

class CheckAchievementsUseCase(
    private val achievementManager: AchievementManager,
) : UseCase<GameResult, List<AchievementDefinition>>() {

    override suspend fun invoke(input: GameResult): List<AchievementDefinition> {
        return achievementManager.checkAndUnlock(input)
    }
}
