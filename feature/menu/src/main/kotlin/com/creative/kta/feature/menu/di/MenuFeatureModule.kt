package com.creative.kta.feature.menu.di

import com.creative.kta.core.di.FeatureModuleInitializer
import com.creative.kta.feature.settings.viewmodel.SettingReducer
import com.creative.kta.feature.settings.viewmodel.SettingViewModel
import com.creative.kta.feature.leaderboard.viewmodel.LeaderboardReducer
import com.creative.kta.feature.leaderboard.viewmodel.LeaderboardViewModel
import com.creative.kta.feature.onboard.MenuOnboardingViewModel
import com.creative.kta.feature.onboard.OnboardingReducer
import com.creative.kta.feature.onboard.OnboardingSideEffectHandler
import com.creative.kta.feature.menu.viewmodel.MenuReducer
import com.creative.kta.feature.menu.viewmodel.MenuViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val menuFeatureModule = module {
    viewModel {
        SettingViewModel(
            reducer = SettingReducer(),
            audioManager = get(),
            hapticManager = get(),
            localDataManager = get(),
            notificationScheduler = get(),
            notificationPermissionChecker = get(),
            context = get(),
        )
    }
    viewModel {
        LeaderboardViewModel(
            reducer = LeaderboardReducer(),
            leaderboardRepository = get(),
            authService = get(),
        )
    }
    viewModel {
        MenuOnboardingViewModel(
            reducer = OnboardingReducer(),
            signInWithGoogleUseCase = get(),
            localDataManager = get(),
            onboardingSideEffectHandler = OnboardingSideEffectHandler(
                analyticsManager = get(),
                notificationScheduler = get(),
                localDataManager = get(),
            ),
        )
    }
    viewModel {
        MenuViewModel(
            reducer = MenuReducer(),
            signInWithGoogleUseCase = get(),
            signInWithEmailUseCase = get(),
            signUpWithEmailUseCase = get(),
            resetPasswordUseCase = get(),
            verifyRecoveryOtpUseCase = get(),
            updatePasswordUseCase = get(),
            signOutUseCase = get(),
            userProfileManager = get(),
            authService = get(),
            audioManager = get(),
            analyticsManager = get(),
        )
    }
}

class MenuFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(menuFeatureModule)
}
