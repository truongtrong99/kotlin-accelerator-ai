package com.creative.kta.feature.onboard

import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.service.analytics.AnalyticsEvent
import com.creative.kta.domain.service.analytics.AnalyticsManager
import com.creative.kta.domain.notification.NotificationScheduler
import dev.drekt.core.SideEffectHandler
import timber.log.Timber

class OnboardingSideEffectHandler(
    private val analyticsManager: AnalyticsManager,
    private val notificationScheduler: NotificationScheduler,
    private val localDataManager: LocalDataManager,
) : SideEffectHandler<OnboardingEffect> {

    override suspend fun handle(effect: OnboardingEffect) {
        when (effect) {
            is OnboardingEffect.LogSignInAnalytics -> {
                analyticsManager.logEvent(
                    AnalyticsEvent.SIGN_IN,
                    mapOf(AnalyticsEvent.Param.AUTH_PROVIDER to effect.provider)
                )
            }

            is OnboardingEffect.ScheduleDailyNotification -> {
                notificationScheduler.scheduleDaily()
                Timber.d("Scheduled daily notifications from onboarding")
            }

            is OnboardingEffect.CompleteOnboarding -> {
                localDataManager.setOnboardingCompleted()
            }
        }
    }
}
