package com.creative.aiquiz.domain.usecase.achievement

import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.domain.manage.achievement.AchievementManager
import com.creative.aiquiz.domain.manage.achievement.AchievementStatus

class GetAchievementsUseCase(
    private val achievementManager: AchievementManager,
) : UseCase<Unit, List<AchievementStatus>>() {

    override suspend fun invoke(input: Unit): List<AchievementStatus> {
        return achievementManager.getAllWithStatus()
    }
}
