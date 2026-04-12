package com.creative.aiquiz.domain.usecase.daily

import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.repo.daily.DailyChallengeRepository

class GetDailyChallengeStatusUseCase(
    private val dailyChallengeRepository: DailyChallengeRepository,
) : UseCase<Unit, GetDailyChallengeStatusUseCase.DailyChallengeStatus>() {

    data class DailyChallengeStatus(
        val isCompletedToday: Boolean,
        val todayScore: Long,
        val totalCompleted: Int,
    )

    override suspend fun invoke(input: Unit): DailyChallengeStatus {
        return DailyChallengeStatus(
            isCompletedToday = dailyChallengeRepository.hasCompletedToday(),
            todayScore = dailyChallengeRepository.getLocalScore(),
            totalCompleted = dailyChallengeRepository.getDailyChallengeCount(),
        )
    }
}
