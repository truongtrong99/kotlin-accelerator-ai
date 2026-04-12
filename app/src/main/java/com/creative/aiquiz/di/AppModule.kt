package com.creative.aiquiz.di

import com.creative.aiquiz.BuildConfig
import com.creative.aiquiz.core.config.DailyChallengeGateConfig
import com.creative.aiquiz.core.config.PremiumGateConfig
import com.creative.aiquiz.domain.notification.NotificationPermissionChecker
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.notification.DailyNotificationScheduler
import com.creative.aiquiz.notification.DailyQuizWorker
import com.creative.aiquiz.notification.hasNotificationPermission
import com.creative.aiquiz.sync.ChargingSyncWorker
import com.creative.aiquiz.ui.launcher.splash.SplashViewModel
// GameViewModel moved to :feature:game module
// MenuViewModel moved to :feature:menu module
// SettingViewModel moved to :feature:settings module
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.worker
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// Note: coreModule is imported from :core module
// Note: dataModule is imported from :data module (provides repos, services)
// Note: domainModule is imported from :domain module (provides managers, use cases)
// Note: settingsFeatureModule is imported from :feature:settings module

val viewModelModule = module {
    viewModel {
        SplashViewModel(
            audioManager = get(),
            dispatchers = get()
        )
    }
    // OnboardingViewModel removed - onboarding now handled by MenuViewModel
    // GameViewModel moved to gameFeatureModule in :feature:game
    // MenuViewModel moved to menuFeatureModule in :feature:menu
    // SettingViewModel moved to settingsFeatureModule in :feature:settings
}

val notificationModule = module {
    worker<DailyQuizWorker> { params ->
        DailyQuizWorker(
            context = androidContext(),
            params = params.get()
        )
    }
    worker<ChargingSyncWorker> { params ->
        ChargingSyncWorker(
            syncManager = get(),
            context = androidContext(),
            params = params.get()
        )
    }

    single<NotificationScheduler> { DailyNotificationScheduler(androidContext()) }

    single<NotificationPermissionChecker> {
        object : NotificationPermissionChecker {
            override fun hasPermission(): Boolean = hasNotificationPermission(androidContext())
        }
    }
}

// App-level build-time config bindings (feature flags, kill-switches)
val appConfigModule = module {
    single<PremiumGateConfig> {
        object : PremiumGateConfig {
            override val isEnabled: Boolean = BuildConfig.PREMIUM_GATE_ENABLED
        }
    }
    single<DailyChallengeGateConfig> {
        object : DailyChallengeGateConfig {
            override val isEnabled: Boolean = BuildConfig.DAILY_CHALLENGE_ENABLED
        }
    }
}
