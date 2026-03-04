package com.creative.aiquiz.feature.menu.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val menuFeatureModule = module {
    viewModel {
        MenuViewModel(
            signInWithGoogleUseCase = get(),
            signInWithEmailUseCase = get(),
            signUpWithEmailUseCase = get(),
            resetPasswordUseCase = get(),
            verifyRecoveryOtpUseCase = get(),
            updatePasswordUseCase = get(),
            signOutUseCase = get(),
            observeUserProfileUseCase = get(),
            observeAuthStateUseCase = get(),
            syncUserProfileUseCase = get(),
            audioManager = get(),
            analyticsManager = get()
        )
    }
}

class MenuFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(menuFeatureModule)
}

