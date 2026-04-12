package com.creative.aiquiz.domain.usecase.daily

import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.repo.daily.DailyChallengeRepository
import timber.log.Timber

class SubmitDailyChallengeUseCase(
    private val dailyChallengeRepository: DailyChallengeRepository,
) : UseCase<SubmitDailyChallengeUseCase.Input, Unit>() {

    data class Input(
        val userId: String?,
        val score: Long,
        val questionsCorrect: Int,
    )

    override suspend fun invoke(input: Input) {
        dailyChallengeRepository.markCompleted(input.score, input.questionsCorrect)
        if (input.userId != null) {
            dailyChallengeRepository.submitScore(input.userId, input.score, input.questionsCorrect)
                .onFailure { e -> Timber.w(e, "Remote score submission failed for userId=${input.userId}") }
        }
    }
}
