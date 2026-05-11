package com.creative.kta.data.di

import com.creative.kta.core.di.ScopeQualifier
import com.creative.kta.data.BuildConfig
import com.creative.kta.data.local.LocalDataStoreManagerImpl
import com.creative.kta.data.manage.achievement.AchievementManagerImpl
import com.creative.kta.data.manage.user.UserProfileManagerImpl
import com.creative.kta.data.repo.achievement.LocalAchievementRepository
import com.creative.kta.data.repo.audio.SoundPoolAudioManager
import com.creative.kta.data.repo.daily.LocalDailyChallengeRepository
import com.creative.kta.data.repo.haptic.VibratorHapticManager
import com.creative.kta.data.repo.history.LocalGameHistoryRepository
import com.creative.kta.data.repo.leaderboard.LeaderboardRepositoryImpl
import com.creative.kta.data.repo.message.LocalTextContentRepositoryImpl
import com.creative.kta.data.repo.question.MockQuestionRepository
import com.creative.kta.data.service.ai.AIHintServiceImpl
import com.creative.kta.data.service.ai.provider.AIHintProvider
import com.creative.kta.data.service.ai.provider.GeminiHintProvider
import com.creative.kta.data.service.ai.provider.LocalHintProvider
import com.creative.kta.data.service.analytics.FirebaseAnalyticsManager
import com.creative.kta.data.service.auth.AuthServiceSupabaseImpl
import com.creative.kta.data.service.subscription.RevenueCatSubscriptionService
import com.creative.kta.data.service.subscription.SubscriptionManagerImpl
import com.creative.kta.data.service.sync.SyncManagerImpl
import com.creative.kta.data.service.user.UserService
import com.creative.kta.data.service.user.UserServiceSupabaseImpl
import com.creative.kta.data.service.config.FirebaseRemoteConfigManager
import com.creative.kta.data.service.config.RemoteConfigManager
import com.creative.kta.data.supabase.SupabaseClientFactory
import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.manage.achievement.AchievementManager
import com.creative.kta.domain.manage.subscription.SubscriptionManager
import com.creative.kta.domain.manage.user.UserProfileManager
import com.creative.kta.domain.repository.achievement.AchievementRepository
import com.creative.kta.domain.repository.daily.DailyChallengeRepository
import com.creative.kta.domain.repository.history.GameHistoryRepository
import com.creative.kta.domain.repository.leaderboard.LeaderboardRepository
import com.creative.kta.domain.repository.message.TextContentRepository
import com.creative.kta.domain.repository.question.QuestionRepository
import com.creative.kta.domain.service.ai.AIHintService
import com.creative.kta.domain.service.analytics.AnalyticsManager
import com.creative.kta.domain.service.audio.AudioManager
import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.domain.service.haptic.HapticManager
import com.creative.kta.domain.service.subscription.SubscriptionService
import com.creative.kta.domain.service.sync.SyncManager
import com.creative.kta.secrets.SecretManager
import com.creative.kta.secrets.SecretManagerImpl
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import timber.log.Timber
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    // Shared Json instance
    single { Json { ignoreUnknownKeys = true } }

    // Secret management (must be defined before Supabase)
    single<SecretManager> { SecretManagerImpl() }

    // Supabase client
    single { SupabaseClientFactory.create(get()) }

    // HTTP client
    single {
        HttpClient(Android) {
            install(ContentNegotiation) {
                json(get<Json>())
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 10_000
                connectTimeoutMillis = 5_000
            }
            if (BuildConfig.IS_DEBUG) {
                install(Logging) {
                    logger = object : Logger {
                        override fun log(message: String) {
                            Timber.tag("KtorHttpClient").d(message)
                        }
                    }
                    level = LogLevel.BODY
                }
            }
        }
    }

    // AI Hint Service
    single<AIHintProvider>(AIHintProviderType.GEMINI) {
        GeminiHintProvider(get(), get(), get())
    }
    single<AIHintProvider>(AIHintProviderType.LOCAL) { LocalHintProvider() }
    single<AIHintService> {
        AIHintServiceImpl(
            remoteConfigManager = get(),
            primaryProvider = get(AIHintProviderType.GEMINI),
            fallbackProvider = get(AIHintProviderType.LOCAL)
        )
    }

    // Local data storage
    single<LocalDataManager> { LocalDataStoreManagerImpl(androidApplication(),get()) }

    single<GameHistoryRepository> { LocalGameHistoryRepository(androidApplication()) }
    single<QuestionRepository> { MockQuestionRepository() }
    single<DailyChallengeRepository> { LocalDailyChallengeRepository(androidApplication(), get(), get()) }
    single<AchievementRepository> { LocalAchievementRepository(androidApplication()) }
    single<TextContentRepository> { LocalTextContentRepositoryImpl(get()) }
    single<LeaderboardRepository> { LeaderboardRepositoryImpl(get(), get()) }
    single<AudioManager> { SoundPoolAudioManager(androidApplication(), get(), get()) }
    single<HapticManager> { VibratorHapticManager(androidApplication(), get()) }

    single<AchievementManager> { AchievementManagerImpl(get(), get(), get()) }
    single<UserProfileManager> { UserProfileManagerImpl(get()) }
    single<AuthService> { AuthServiceSupabaseImpl(get(), get()) }
    single<UserService> { UserServiceSupabaseImpl(get(), get()) }
    single<SubscriptionService> { RevenueCatSubscriptionService() }
    single<SubscriptionManager> { SubscriptionManagerImpl(get(), get(ScopeQualifier.SINGLETON)) }
    single<SyncManager> { SyncManagerImpl(get(), get(), get(), get()) }

    // Firebase Analytics
    single { FirebaseAnalytics.getInstance(androidContext()) }
    single<AnalyticsManager> { FirebaseAnalyticsManager(get()) }

    // Firebase Remote Config
    single {
        FirebaseRemoteConfig.getInstance().apply {
            setDefaultsAsync(com.creative.kta.data.R.xml.remote_config_defaults)
            setConfigSettingsAsync(
                remoteConfigSettings {
                    minimumFetchIntervalInSeconds = if (BuildConfig.IS_DEBUG) 0 else 3600
                }
            )
        }
    }
    single<RemoteConfigManager> {
        FirebaseRemoteConfigManager(get(), get(), get(), get(ScopeQualifier.SINGLETON))
    }
}
