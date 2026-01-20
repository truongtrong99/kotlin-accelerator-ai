package com.creative.aiquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import com.creative.aiquiz.biz.notification.DailyNotificationScheduler
import com.creative.aiquiz.biz.notification.hasNotificationPermission
import com.creative.aiquiz.ui.theme.AppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.android.inject
import timber.log.Timber

/**
 * Main activity for the AI Quiz app.
 *
 * Entry point that sets up:
 * - Edge-to-edge display
 * - App theme (dark mode with gradients)
 * - Navigation system via AppNavHost
 * - Koin dependency injection (initialized in QuizApp)
 */
class LauncherActivity : ComponentActivity() {

    private val notificationScheduler: DailyNotificationScheduler by inject()
    private val localDataManager: LocalDataManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        Timber.d("onCreate: LauncherActivity starting")
        enableEdgeToEdge()
        setContent {
            AppTheme {
                AppContent()
            }
        }
        Timber.d("onCreate: LauncherActivity initialized")
    }

    override fun onResume() {
        super.onResume()
        Timber.d("onResume: LauncherActivity resumed")
        // Cancel existing and reschedule in debug for testing
        notificationScheduler.cancel()
    }

    /**
     * Schedule daily notification when user leaves the app.
     * Only schedules if notification is enabled in settings and permission is granted.
     */
    override fun onPause() {
        super.onPause()
        Timber.d("onPause: LauncherActivity paused")
        scheduleNotificationIfEnabled()
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("onDestroy: LauncherActivity destroyed")
    }

    private fun scheduleNotificationIfEnabled() {
        runCatching {
            val settings = runBlocking { localDataManager.userSetting.first() }
            val hasPermission = hasNotificationPermission(this)

            if (settings.notificationEnabled && hasPermission) {
                notificationScheduler.scheduleDaily()
                Timber.d("Daily notification scheduled on app pause")
            } else {
                Timber.d("Notification skipped: enabled=${settings.notificationEnabled}, permission=$hasPermission")
            }
        }.onFailure { e ->
            Timber.e(e, "Failed to schedule notification on pause")
        }
    }
}

