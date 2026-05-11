package com.creative.kta.domain.usecase.daily

import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.repository.daily.DailyChallengeRepository
import com.creative.kta.domain.repository.daily.DailyChallengeScore

class GetDailyLeaderboardUseCase(
    private val dailyChallengeRepository: DailyChallengeRepository,
) : UseCase<Unit, Result<List<DailyChallengeScore>>>() {

    override suspend fun invoke(input: Unit): Result<List<DailyChallengeScore>> {
        return dailyChallengeRepository.fetchDailyLeaderboard()
    }
}
