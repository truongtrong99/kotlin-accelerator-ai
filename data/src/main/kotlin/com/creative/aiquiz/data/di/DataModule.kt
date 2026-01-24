package com.creative.aiquiz.data.di

import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.local.LocalDataStoreManagerImpl
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.SoundPoolAudioManager
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardRepository
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardRepositoryImpl
import com.creative.aiquiz.data.repo.message.LocalTextContentRepositoryImpl
import com.creative.aiquiz.data.repo.message.TextContentRepository
import com.creative.aiquiz.data.repo.question.MockQuestionRepository
import com.creative.aiquiz.data.repo.question.QuestionRepository
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthServiceSupabaseImpl
import com.creative.aiquiz.data.service.sync.SyncManager
import com.creative.aiquiz.data.service.sync.SyncManagerImpl
import com.creative.aiquiz.data.service.user.UserService
import com.creative.aiquiz.data.service.user.UserServiceSupabaseImpl
import com.creative.aiquiz.data.supabase.SupabaseClientFactory
import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.SecretManagerImpl
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val dataModule = module {
    // Secret management (must be defined before Supabase)
    single<SecretManager> { SecretManagerImpl() }

    // Supabase client
    single { SupabaseClientFactory.create(get()) }

    // Local data storage
    single<LocalDataManager> { LocalDataStoreManagerImpl(androidApplication()) }

    // Repositories
    single<QuestionRepository> { MockQuestionRepository(get()) }
    single<TextContentRepository> { LocalTextContentRepositoryImpl(get()) }
    single<LeaderboardRepository> { LeaderboardRepositoryImpl(get(), get()) }
    single<AudioManager> { SoundPoolAudioManager(androidApplication(), get(), get()) }

    single<AuthService> { AuthServiceSupabaseImpl(get(), get()) }
    single<UserService> { UserServiceSupabaseImpl(get(), get()) }
    single<SyncManager> { SyncManagerImpl(get(), get(), get(), get()) }
}
