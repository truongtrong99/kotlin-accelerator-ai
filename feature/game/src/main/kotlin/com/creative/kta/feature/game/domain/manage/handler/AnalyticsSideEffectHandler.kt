package com.creative.kta.feature.game.domain.manage.handler

import com.creative.kta.domain.service.analytics.AnalyticsManager
import com.creative.kta.feature.game.domain.manage.GameSideEffect
import dev.drekt.core.SideEffectHandler

class AnalyticsSideEffectHandler(
    private val analyticsManager: AnalyticsManager,
) : SideEffectHandler<GameSideEffect> {

    override suspend fun handle(effect: GameSideEffect) {
        if (effect !is GameSideEffect.LogAnalytics) return
        analyticsManager.logEvent(effect.event, effect.params)
    }
}
