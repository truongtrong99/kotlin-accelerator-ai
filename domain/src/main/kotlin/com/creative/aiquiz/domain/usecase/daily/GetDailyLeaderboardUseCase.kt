package com.creative.aiquiz.domain.usecase.daily

import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.repo.daily.DailyChallengeRepository
import com.creative.aiquiz.data.repo.daily.DailyChallengeScore

class GetDailyLeaderboardUseCase(
    private val dailyChallengeRepository: DailyChallengeRepository,
) : UseCase<Unit, Result<List<DailyChallengeScore>>>() {

    override suspend fun invoke(input: Unit): Result<List<DailyChallengeScore>> {
        return dailyChallengeRepository.fetchDailyLeaderboard()
    }
}
