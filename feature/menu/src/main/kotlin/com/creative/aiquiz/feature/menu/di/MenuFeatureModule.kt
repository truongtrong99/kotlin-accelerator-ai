package com.creative.aiquiz.feature.menu.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.settings.viewmodel.SettingReducer
import com.creative.aiquiz.feature.settings.viewmodel.SettingViewModel
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardReducer
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardViewModel
import com.creative.aiquiz.feature.onboard.MenuOnboardingViewModel
import com.creative.aiquiz.feature.onboard.OnboardingReducer
import com.creative.aiquiz.feature.onboard.OnboardingSideEffectHandler
import com.creative.aiquiz.feature.menu.viewmodel.MenuReducer
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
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
