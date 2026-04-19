package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import dev.drekt.core.SideEffectHandler
import kotlinx.coroutines.withContext
import timber.log.Timber

class GameStatsSideEffectHandler(
    private val userProfileManager: UserProfileManager,
    private val dispatchers: QzDispatchers,
) : SideEffectHandler<GameSideEffect> {

    companion object {
        private const val TAG = "GameStatsHandler"
    }

    override suspend fun handle(effect: GameSideEffect) {
        when (effect) {
            is GameSideEffect.RecordGameStats -> recordGameStats(effect.moneyWon, effect.questionCount)
            else -> Unit
        }
    }

    private suspend fun recordGameStats(moneyWon: Long, questionCount: Long) = withContext(dispatchers.io) {
        Timber.tag(TAG).i("recordGameStats: money=%d", moneyWon)
        userProfileManager.addGameStats(
            moneyWon = moneyWon,
            questionCount = questionCount,
        )
    }
}
