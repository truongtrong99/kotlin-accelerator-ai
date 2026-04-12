package com.creative.aiquiz.feature.menu.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.settings.viewmodel.SettingViewModel
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardViewModel
import com.creative.aiquiz.feature.onboard.MenuOnboardingViewModel
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val menuFeatureModule = module {
    viewModelOf(::SettingViewModel)
    viewModelOf(::LeaderboardViewModel)
    viewModelOf(::MenuOnboardingViewModel)
    viewModel {
        MenuViewModel(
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

