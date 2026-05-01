package com.creative.kta.domain.usecase.achievement

import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.manage.achievement.AchievementManager
import com.creative.kta.domain.manage.achievement.AchievementStatus

class GetAchievementsUseCase(
    private val achievementManager: AchievementManager,
) : UseCase<Unit, List<AchievementStatus>>() {

    override suspend fun invoke(input: Unit): List<AchievementStatus> {
        return achievementManager.getAllWithStatus()
    }
}
