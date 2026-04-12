package com.creative.aiquiz.domain.usecase.achievement

import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.domain.manage.achievement.AchievementDefinition
import com.creative.aiquiz.domain.manage.achievement.AchievementManager
import com.creative.aiquiz.domain.manage.achievement.GameResult

class CheckAchievementsUseCase(
    private val achievementManager: AchievementManager,
) : UseCase<GameResult, List<AchievementDefinition>>() {

    override suspend fun invoke(input: GameResult): List<AchievementDefinition> {
        return achievementManager.checkAndUnlock(input)
    }
}
