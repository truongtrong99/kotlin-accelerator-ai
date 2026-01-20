package com.creative.aiquiz

import android.app.Application
import com.creative.aiquiz.biz.notification.NotificationChannelManager
import com.creative.aiquiz.di.appModule
import com.creative.aiquiz.di.coreModule
import com.creative.aiquiz.di.domainModule
import com.creative.aiquiz.di.notificationModule
import com.creative.aiquiz.di.useCaseModule
import com.creative.aiquiz.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        Timber.d("Initializing AI Quiz application")
        
        startKoin {
            androidLogger(Level.INFO)
            androidContext(this@App)
            // Enable Koin WorkManager factory for DI in Workers
            workManagerFactory()
            modules(
                coreModule,
                appModule,
                domainModule,
                useCaseModule,
                viewModelModule,
                notificationModule,
            )
        }

        Timber.d("Koin dependency injection initialized successfully")

        // Create notification channels
        NotificationChannelManager.createChannels(this)
    }
}
