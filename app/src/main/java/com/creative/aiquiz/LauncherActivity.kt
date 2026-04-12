package com.creative.aiquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.notification.hasNotificationPermission
import com.creative.aiquiz.theme.AppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import timber.log.Timber

class LauncherActivity : ComponentActivity() {

    private val notificationScheduler: NotificationScheduler by inject()
    private val localDataManager: LocalDataManager by inject()
    private val audioManager: AudioManager by inject()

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

        notificationScheduler.cancel()

        // Resume background music (no-op if not yet started by splash)
        lifecycleScope.launch {
            audioManager.resumeBackgroundMusic()
        }
    }

    override fun onPause() {
        super.onPause()
        Timber.d("onPause: LauncherActivity paused")
        scheduleNotificationIfEnabled()

        // Pause background music so it resumes in-place when user returns
        lifecycleScope.launch {
            audioManager.pauseBackgroundMusic()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("onDestroy: LauncherActivity destroyed")

        lifecycleScope.launch {
            audioManager.release()
        }
    }

    private fun scheduleNotificationIfEnabled() {
        val hasPermission = hasNotificationPermission(this)
        if (!hasPermission) return

        lifecycleScope.launch {
            try {
                val settings = localDataManager.userSetting.first()
                if (settings.notificationEnabled) {
                    notificationScheduler.scheduleDaily(settings.notificationHour, settings.notificationMinute)
                    Timber.d("Daily notification scheduled on app pause at %02d:%02d", settings.notificationHour, settings.notificationMinute)
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to schedule notification on pause")
            }
        }
    }
}

