package com.creative.aiquiz

import android.app.Application
import com.creative.aiquiz.core.di.FeatureRegistry
import com.creative.aiquiz.core.di.coreModule
import com.creative.aiquiz.data.di.dataModule
import com.creative.aiquiz.di.notificationModule
import com.creative.aiquiz.di.viewModelModule
import com.creative.aiquiz.domain.di.domainModule
import com.creative.aiquiz.notification.NotificationChannelManager
import com.creative.aiquiz.sync.ScheduleChargingSyncUseCase
import androidx.work.WorkManager
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("Initializing Kotlin Accelerator AI application")

        startKoin {
            androidLogger(Level.INFO)
            androidContext(this@App)
            // Enable Koin WorkManager factory for DI in Workers
            workManagerFactory()
            modules(

                coreModule,
                dataModule,
                domainModule,
                viewModelModule,
                notificationModule,
            )
            modules(FeatureRegistry.discoverFeatureModules())
        }

        Timber.d("Koin dependency injection initialized successfully")

        NotificationChannelManager.createChannels(this)

        ScheduleChargingSyncUseCase(WorkManager.getInstance(this)).invoke()
    }
}
