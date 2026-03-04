package com.creative.aiquiz.domain.di

import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.domain.manage.user.UserProfileManagerImpl
import com.creative.aiquiz.domain.usecase.auth.ResetPasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
import com.creative.aiquiz.domain.usecase.auth.SignUpWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.UpdatePasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.VerifyRecoveryOtpUseCase
import com.creative.aiquiz.domain.usecase.profile.ObserveUserProfileUseCase
import com.creative.aiquiz.domain.usecase.profile.SyncUserProfileUseCase
import com.creative.aiquiz.domain.usecase.state.ObserveAuthStateUseCase
import org.koin.dsl.module

val domainModule = module {
    // User management
    single<UserProfileManager> { UserProfileManagerImpl(get()) }

    // Auth UseCases
    factory { SignInWithGoogleUseCase(get(), get()) }
    factory { SignInWithEmailUseCase(get()) }
    factory { SignUpWithEmailUseCase(get()) }
    factory { ResetPasswordUseCase(get()) }
    factory { VerifyRecoveryOtpUseCase(get()) }
    factory { UpdatePasswordUseCase(get()) }
    factory { SignOutUseCase(get(), get()) }

    factory { ObserveUserProfileUseCase(get()) }
    factory { SyncUserProfileUseCase(get()) }

    factory { ObserveAuthStateUseCase(get()) }
}
