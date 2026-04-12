package com.creative.aiquiz

import android.app.Application
import com.creative.aiquiz.core.di.FeatureRegistry
import com.creative.aiquiz.core.di.coreModule
import com.creative.aiquiz.data.di.dataModule
import com.creative.aiquiz.di.appConfigModule
import com.creative.aiquiz.di.notificationModule
import com.creative.aiquiz.di.viewModelModule
import com.creative.aiquiz.domain.di.domainModule
import com.creative.aiquiz.notification.NotificationChannelManager
import com.creative.aiquiz.sync.ScheduleChargingSyncUseCase
import androidx.work.WorkManager
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import com.revenuecat.purchases.LogLevel as RCLogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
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

        // RevenueCat configured only when premium gate enabled (zero overhead otherwise).
        // Gate is a build-time kill-switch — see PremiumGateConfig and app/build.gradle.kts.
        if (BuildConfig.PREMIUM_GATE_ENABLED) {
            if (BuildConfig.DEBUG) {
                Purchases.logLevel = RCLogLevel.DEBUG
            }
            val rcApiKey = BuildConfig.REVENUECAT_API_KEY
            if (rcApiKey.isNotBlank()) {
                Purchases.configure(PurchasesConfiguration.Builder(this, rcApiKey).build())
                Timber.d("RevenueCat configured")
            } else {
                Timber.w("RevenueCat API key missing — subscription features disabled")
            }
        } else {
            Timber.d("Premium gate disabled — RevenueCat init skipped")
        }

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
                appConfigModule,
            )
            modules(FeatureRegistry.discoverFeatureModules())
        }

        Timber.d("Koin dependency injection initialized successfully")

        NotificationChannelManager.createChannels(this)

        ScheduleChargingSyncUseCase(WorkManager.getInstance(this)).invoke()
    }
}
