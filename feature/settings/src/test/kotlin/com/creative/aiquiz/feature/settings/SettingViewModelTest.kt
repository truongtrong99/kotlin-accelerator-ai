package com.creative.aiquiz.feature.settings

import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.local.UserSettingLocal
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.domain.notification.NotificationPermissionChecker
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.feature.settings.viewmodel.SettingViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingViewModelTest {

    private lateinit var mockAudioManager: AudioManager
    private lateinit var mockLocalDataManager: LocalDataManager
    private lateinit var mockNotificationScheduler: NotificationScheduler
    private lateinit var mockNotificationPermissionChecker: NotificationPermissionChecker

    private val testDispatcher = StandardTestDispatcher()

    private val defaultSetting = UserSettingLocal(
        soundEnabled = true,
        musicEnabled = true,
        notificationEnabled = false
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockAudioManager = mockk(relaxed = true)
        mockLocalDataManager = mockk(relaxed = true)
        mockNotificationScheduler = mockk(relaxed = true)
        mockNotificationPermissionChecker = mockk(relaxed = true)

        every { mockLocalDataManager.userSetting } returns flowOf(defaultSetting)
        every { mockNotificationPermissionChecker.hasPermission() } returns false
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): SettingViewModel {
        return SettingViewModel(
            audioManager = mockAudioManager,
            localDataManager = mockLocalDataManager,
            notificationScheduler = mockNotificationScheduler,
            notificationPermissionChecker = mockNotificationPermissionChecker,
        )
    }

    @Test
    fun `createViewModel initializes successfully`() {
        createViewModel()
    }
}
