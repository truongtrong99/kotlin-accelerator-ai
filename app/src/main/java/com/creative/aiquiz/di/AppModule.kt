package com.creative.aiquiz.di

import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.creative.aiquiz.biz.dispatchers.QzDispatchersImpl
import com.creative.aiquiz.biz.notification.DailyNotificationScheduler
import com.creative.aiquiz.biz.notification.DailyQuizWorker
import com.creative.aiquiz.biz.manage.game.AnswerProcessor
import com.creative.aiquiz.biz.manage.game.GameManager
import com.creative.aiquiz.biz.manage.game.GameManagerImpl
import com.creative.aiquiz.biz.manage.game.OverlayController
import com.creative.aiquiz.biz.manage.game.OverlayQueueManager
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import com.creative.aiquiz.biz.manage.local.LocalDataStoreManagerImpl
import com.creative.aiquiz.biz.manage.user.UserProfileManager
import com.creative.aiquiz.biz.manage.user.UserProfileManagerImpl
import com.creative.aiquiz.biz.repo.audio.AudioManager
import com.creative.aiquiz.biz.repo.audio.SoundPoolAudioManager
import com.creative.aiquiz.biz.repo.leaderboard.LeaderboardRepository
import com.creative.aiquiz.biz.repo.leaderboard.LeaderboardRepositoryImpl
import com.creative.aiquiz.biz.repo.lifeline.DefaultLifelineHelper
import com.creative.aiquiz.biz.repo.lifeline.LifelineHelper
import com.creative.aiquiz.biz.repo.message.LocalTextContentRepositoryImpl
import com.creative.aiquiz.biz.repo.message.TextContentRepository
import com.creative.aiquiz.biz.repo.question.MockQuestionRepository
import com.creative.aiquiz.biz.repo.question.QuestionRepository
import com.creative.aiquiz.biz.service.auth.AuthService
import com.creative.aiquiz.biz.service.auth.AuthServiceSupabaseImpl
import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.SecretManagerImpl
import com.creative.aiquiz.biz.service.sync.SyncManager
import com.creative.aiquiz.biz.service.sync.SyncManagerImpl
import com.creative.aiquiz.biz.service.user.UserService
import com.creative.aiquiz.biz.service.user.UserServiceSupabaseImpl
import com.creative.aiquiz.biz.supabase.SupabaseClientFactory
import com.creative.aiquiz.biz.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.biz.usecase.auth.SignOutUseCase
import com.creative.aiquiz.biz.usecase.profile.ObserveUserProfileUseCase
import com.creative.aiquiz.biz.usecase.profile.SyncUserProfileUseCase
import com.creative.aiquiz.biz.usecase.state.ObserveAuthStateUseCase
import com.creative.aiquiz.biz.util.GameTimer
import com.creative.aiquiz.ui.launcher.splash.SplashViewModel
import com.creative.aiquiz.ui.viewmodel.SettingViewModel
import com.creative.aiquiz.ui.viewmodel.game.GameViewModel
import com.creative.aiquiz.ui.viewmodel.menu.MenuViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

val coreModule = module {
    factory<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Main) }
    single<QzDispatchers> { QzDispatchersImpl() }
}

val appModule = module {
    single<QuestionRepository> { MockQuestionRepository(get()) }
    single<TextContentRepository> { LocalTextContentRepositoryImpl(get()) }
    single<LocalDataManager> { LocalDataStoreManagerImpl(androidApplication()) }
    single<UserProfileManager> { UserProfileManagerImpl(get()) }
    single<AudioManager> { SoundPoolAudioManager(androidApplication(), get(), get()) }
    // Secret management (must be defined before Supabase)
    single<SecretManager> { SecretManagerImpl() }
    // Supabase and Auth (with persistent session storage)
    single { SupabaseClientFactory.create(get()) }
    single<AuthService> { AuthServiceSupabaseImpl(get(), get()) }
    // Remote repositories
    single<LeaderboardRepository> { LeaderboardRepositoryImpl(get(), get()) }
    // Sync manager
    single<SyncManager> { SyncManagerImpl(get(), get(), get(), get()) }
    single<UserService> { UserServiceSupabaseImpl(get(), get()) }
}

val domainModule = module {
    factory { GameTimer(get()) }
    single<LifelineHelper> { DefaultLifelineHelper(get()) }

    // Game state management components
    factory { AnswerProcessor() }
    factory { OverlayQueueManager() }
    factory { OverlayController(get()) }
    factory<GameManager> {
        GameManagerImpl(
            questionRepository = get(),
            lifelineHelper = get(),
            answerProcessor = get(),
            overlayController = get(),
            dispatchers = get(),
            gameTimer = get(),
            userProfileManager = get()
        )
    }
}

val useCaseModule = module {
    // Auth UseCases
    factory { SignInWithGoogleUseCase(get(), get()) }
    factory { SignOutUseCase(get(), get()) }

    // Profile UseCases
    factory { ObserveUserProfileUseCase(get()) }
    factory { SyncUserProfileUseCase(get()) }

    // State UseCases
    factory { ObserveAuthStateUseCase(get()) }
}

val viewModelModule = module {
    viewModel {
        SplashViewModel(
            audioManager = get()
        )
    }
    viewModel {
        GameViewModel(
            gameManager = get(),
            textContentRepository = get(),
            audioManager = get(),
        )
    }
    viewModel {
        MenuViewModel(
            signInWithGoogleUseCase = get(),
            signOutUseCase = get(),
            observeUserProfileUseCase = get(),
            observeAuthStateUseCase = get(),
            syncUserProfileUseCase = get(),
            audioManager = get()
        )
    }
    viewModel {
        SettingViewModel(
            application = androidApplication(),
            audioManager = get(),
            localDataManager = get(),
            notificationScheduler = get()
        )
    }
}

/**
 * Notification module for daily quiz notifications.
 * Provides WorkManager worker with DI and notification scheduler.
 */
val notificationModule = module {
    // Worker with DI (Koin injects QuestionRepository)
    workerOf(::DailyQuizWorker)

    // Scheduler singleton
    single { DailyNotificationScheduler(androidContext()) }
}
