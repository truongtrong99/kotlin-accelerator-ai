package com.creative.aiquiz.feature.menu.viewmodel.handler

import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.feature.menu.viewmodel.MenuEffect
import dev.drekt.core.SideEffectHandler

class MenuAnalyticsSideEffectHandler(
    private val analyticsManager: AnalyticsManager,
) : SideEffectHandler<MenuEffect> {

    override suspend fun handle(effect: MenuEffect) {
        when (effect) {
            is MenuEffect.LogAnalytics -> analyticsManager.logEvent(effect.event, effect.params)
            else -> Unit
        }
    }
}
