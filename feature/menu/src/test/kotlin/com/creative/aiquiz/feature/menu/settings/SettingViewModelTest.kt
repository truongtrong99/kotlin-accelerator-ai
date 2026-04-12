package com.creative.aiquiz.feature.menu.settings

import android.content.Context
import app.cash.turbine.test
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.local.UserSettingLocal
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.haptic.HapticManager
import com.creative.aiquiz.domain.notification.NotificationPermissionChecker
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.feature.settings.dialog.TimePickerDialogUiState
import com.creative.aiquiz.feature.settings.screen.SettingItem
import com.creative.aiquiz.feature.settings.viewmodel.SettingUiEvent
import com.creative.aiquiz.feature.settings.viewmodel.SettingViewModel
import com.creative.aiquiz.feature.settings.SettingType
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingViewModelTest {

    private lateinit var mockAudioManager: AudioManager
    private lateinit var mockHapticManager: HapticManager
    private lateinit var mockLocalDataManager: LocalDataManager
    private lateinit var mockNotificationScheduler: NotificationScheduler
    private lateinit var mockNotificationPermissionChecker: NotificationPermissionChecker
    private lateinit var mockContext: Context

    private val testDispatcher = StandardTestDispatcher()

    private val defaultSetting = UserSettingLocal(
        soundEnabled = true,
        musicEnabled = true,
        hapticEnabled = true,
        notificationEnabled = false
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockAudioManager = mockk(relaxed = true)
        mockHapticManager = mockk(relaxed = true)
        mockLocalDataManager = mockk(relaxed = true)
        mockNotificationScheduler = mockk(relaxed = true)
        mockNotificationPermissionChecker = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)

        every { mockLocalDataManager.userSetting } returns flowOf(defaultSetting)
        every { mockNotificationPermissionChecker.hasPermission() } returns false
        every { mockContext.getString(any()) } returns "Test String"
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val mockSubscriptionManager: com.creative.aiquiz.domain.manage.subscription.SubscriptionManager = mockk(relaxed = true) {
        every { isPremium } returns kotlinx.coroutines.flow.MutableStateFlow(false)
    }

    private val mockPremiumGateConfig: com.creative.aiquiz.core.config.PremiumGateConfig = mockk {
        every { isEnabled } returns true  // Default: gate enabled for legacy tests
    }

    private fun createViewModel(): SettingViewModel {
        return SettingViewModel(
            audioManager = mockAudioManager,
            hapticManager = mockHapticManager,
            localDataManager = mockLocalDataManager,
            notificationScheduler = mockNotificationScheduler,
            notificationPermissionChecker = mockNotificationPermissionChecker,
            subscriptionManager = mockSubscriptionManager,
            restorePurchasesUseCase = mockk(relaxed = true),
            premiumGateConfig = mockPremiumGateConfig,
            context = mockContext,
        )
    }

    // region Initialization Tests

    @Test
    fun `createViewModel initializes successfully`() {
        createViewModel()
    }

    @Test
    fun `settingUiState initial value has empty list`() = runTest {
        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            val initial = awaitItem()
            assertTrue(initial.listSettingItems.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region Premium Gate Tests

    @Test
    fun `subscription items hidden when premium gate disabled`() = runTest {
        every { mockPremiumGateConfig.isEnabled } returns false
        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            val hasSubscriptionStatus = state.listSettingItems.any {
                it is SettingItem.SettingItemActionUiState && it.settingType == SettingType.SUBSCRIPTION_STATUS
            }
            val hasRestore = state.listSettingItems.any {
                it is SettingItem.SettingItemActionUiState && it.settingType == SettingType.RESTORE_PURCHASES
            }
            assertFalse(hasSubscriptionStatus)
            assertFalse(hasRestore)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `subscription items visible when premium gate enabled`() = runTest {
        every { mockPremiumGateConfig.isEnabled } returns true
        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            val hasSubscriptionStatus = state.listSettingItems.any {
                it is SettingItem.SettingItemActionUiState && it.settingType == SettingType.SUBSCRIPTION_STATUS
            }
            assertTrue(hasSubscriptionStatus)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region settingUiState Tests

    @Test
    fun `settingUiState when notifications disabled then shows 4 items`() = runTest {
        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            assertEquals(6, state.listSettingItems.size) // 4 switches + 2 subscription actions
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `settingUiState contains sound music haptic and notification switches`() = runTest {
        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            val switchItems = state.listSettingItems.filterIsInstance<SettingItem.SettingItemSwitchUiState>()
            assertEquals(4, switchItems.size)
            assertEquals(SettingType.SOUND, switchItems[0].settingType)
            assertEquals(SettingType.MUSIC, switchItems[1].settingType)
            assertEquals(SettingType.HAPTIC, switchItems[2].settingType)
            assertEquals(SettingType.NOTIFICATIONS, switchItems[3].settingType)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `settingUiState reflects sound and music enabled state`() = runTest {
        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            val switchItems = state.listSettingItems.filterIsInstance<SettingItem.SettingItemSwitchUiState>()
            assertTrue(switchItems[0].isEnabled) // sound
            assertTrue(switchItems[1].isEnabled) // music
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `settingUiState when notifications enabled with permission then shows time picker item`() = runTest {
        val settingWithNotification = defaultSetting.copy(notificationEnabled = true)
        every { mockLocalDataManager.userSetting } returns flowOf(settingWithNotification)
        every { mockNotificationPermissionChecker.hasPermission() } returns true

        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            assertEquals(7, state.listSettingItems.size) // 4 switches + 1 time picker + 2 subscription actions
            val timePickerItem = state.listSettingItems.filterIsInstance<SettingItem.SettingItemTimePickerUiState>()
            assertEquals(1, timePickerItem.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `settingUiState when notifications enabled without permission then hides time picker`() = runTest {
        val settingWithNotification = defaultSetting.copy(notificationEnabled = true)
        every { mockLocalDataManager.userSetting } returns flowOf(settingWithNotification)
        every { mockNotificationPermissionChecker.hasPermission() } returns false

        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            assertEquals(6, state.listSettingItems.size) // 4 switches + 2 subscription actions (no time picker)
            val timePickerItems = state.listSettingItems.filterIsInstance<SettingItem.SettingItemTimePickerUiState>()
            assertTrue(timePickerItems.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `settingUiState notification switch shows false when enabled but no permission`() = runTest {
        val settingWithNotification = defaultSetting.copy(notificationEnabled = true)
        every { mockLocalDataManager.userSetting } returns flowOf(settingWithNotification)
        every { mockNotificationPermissionChecker.hasPermission() } returns false

        val viewModel = createViewModel()
        viewModel.settingUiState.test {
            awaitItem() // initial empty
            val state = awaitItem()
            val notifSwitch = state.listSettingItems
                .filterIsInstance<SettingItem.SettingItemSwitchUiState>()
                .first { it.settingType == SettingType.NOTIFICATIONS }
            assertFalse(notifSwitch.isEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region toggleSetting Tests

    @Test
    fun `toggleSetting sound calls audioManager setSoundEnabled`() = runTest {
        val viewModel = createViewModel()
        val soundItem = SettingItem.SettingItemSwitchUiState(
            iconRes = 0, text = "Sound", isEnabled = true, settingType = SettingType.SOUND
        )
        viewModel.toggleSetting(soundItem)
        advanceUntilIdle()
        coVerify { mockAudioManager.setSoundEnabled(false) }
    }

    @Test
    fun `toggleSetting music calls audioManager setMusicEnabled`() = runTest {
        val viewModel = createViewModel()
        val musicItem = SettingItem.SettingItemSwitchUiState(
            iconRes = 0, text = "Music", isEnabled = true, settingType = SettingType.MUSIC
        )
        viewModel.toggleSetting(musicItem)
        advanceUntilIdle()
        coVerify { mockAudioManager.setMusicEnabled(false) }
    }

    @Test
    fun `toggleSetting haptic calls hapticManager setHapticEnabled`() = runTest {
        val viewModel = createViewModel()
        val hapticItem = SettingItem.SettingItemSwitchUiState(
            iconRes = 0, text = "Haptic", isEnabled = true, settingType = SettingType.HAPTIC
        )
        viewModel.toggleSetting(hapticItem)
        advanceUntilIdle()
        coVerify { mockHapticManager.setHapticEnabled(false) }
    }

    @Test
    fun `toggleSetting notifications on with permission then schedules and persists`() = runTest {
        every { mockNotificationPermissionChecker.hasPermission() } returns true
        every { mockLocalDataManager.userSetting } returns flowOf(defaultSetting)

        val viewModel = createViewModel()
        val notifItem = SettingItem.SettingItemSwitchUiState(
            iconRes = 0, text = "Notifications", isEnabled = false, settingType = SettingType.NOTIFICATIONS
        )
        viewModel.toggleSetting(notifItem)
        advanceUntilIdle()

        verify { mockNotificationScheduler.scheduleDaily(any(), any()) }
        coVerify { mockLocalDataManager.saveUserSetting(match { it.notificationEnabled }) }
    }

    @Test
    fun `toggleSetting notifications on without permission then emits RequestNotificationPermission`() = runTest {
        every { mockNotificationPermissionChecker.hasPermission() } returns false

        val viewModel = createViewModel()
        viewModel.uiEvents.test {
            val notifItem = SettingItem.SettingItemSwitchUiState(
                iconRes = 0, text = "Notifications", isEnabled = false, settingType = SettingType.NOTIFICATIONS
            )
            viewModel.toggleSetting(notifItem)
            advanceUntilIdle()
            assertEquals(SettingUiEvent.RequestNotificationPermission, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggleSetting notifications on without permission then does not persist setting`() = runTest {
        every { mockNotificationPermissionChecker.hasPermission() } returns false

        val viewModel = createViewModel()
        val notifItem = SettingItem.SettingItemSwitchUiState(
            iconRes = 0, text = "Notifications", isEnabled = false, settingType = SettingType.NOTIFICATIONS
        )
        viewModel.toggleSetting(notifItem)
        advanceUntilIdle()

        coVerify(exactly = 0) { mockLocalDataManager.saveUserSetting(any()) }
    }

    @Test
    fun `toggleSetting notifications off then cancels and persists false`() = runTest {
        val viewModel = createViewModel()
        val notifItem = SettingItem.SettingItemSwitchUiState(
            iconRes = 0, text = "Notifications", isEnabled = true, settingType = SettingType.NOTIFICATIONS
        )
        viewModel.toggleSetting(notifItem)
        advanceUntilIdle()

        verify { mockNotificationScheduler.cancel() }
        coVerify { mockLocalDataManager.saveUserSetting(match { !it.notificationEnabled }) }
    }

    // endregion

    // region Time Picker Dialog Tests

    @Test
    fun `timePickerDialogState initial value is not visible`() {
        val viewModel = createViewModel()
        assertFalse(viewModel.timePickerDialogState.value.visible)
    }

    @Test
    fun `showTimePicker updates state to visible with given time`() {
        val viewModel = createViewModel()
        viewModel.showTimePicker(14, 30)
        val state = viewModel.timePickerDialogState.value
        assertTrue(state.visible)
        assertEquals(14, state.hour)
        assertEquals(30, state.minute)
    }

    @Test
    fun `dismissTimePicker sets visible to false`() {
        val viewModel = createViewModel()
        viewModel.showTimePicker(14, 30)
        viewModel.dismissTimePicker()
        assertFalse(viewModel.timePickerDialogState.value.visible)
    }

    @Test
    fun `timePickerDialogState has default hour 20 and minute 0`() {
        val viewModel = createViewModel()
        val state = viewModel.timePickerDialogState.value
        assertEquals(TimePickerDialogUiState(), state)
        assertEquals(20, state.hour)
        assertEquals(0, state.minute)
    }

    // endregion

    // region onNotificationTimeSelected Tests

    @Test
    fun `onNotificationTimeSelected dismisses time picker`() = runTest {
        val viewModel = createViewModel()
        viewModel.showTimePicker(14, 30)
        viewModel.onNotificationTimeSelected(18, 45)
        advanceUntilIdle()
        assertFalse(viewModel.timePickerDialogState.value.visible)
    }

    @Test
    fun `onNotificationTimeSelected saves updated setting`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(defaultSetting)

        val viewModel = createViewModel()
        viewModel.onNotificationTimeSelected(18, 45)
        advanceUntilIdle()

        coVerify {
            mockLocalDataManager.saveUserSetting(match {
                it.notificationHour == 18 && it.notificationMinute == 45
            })
        }
    }

    @Test
    fun `onNotificationTimeSelected when notifications enabled with permission then reschedules`() = runTest {
        val enabledSetting = defaultSetting.copy(notificationEnabled = true)
        every { mockLocalDataManager.userSetting } returns flowOf(enabledSetting)
        every { mockNotificationPermissionChecker.hasPermission() } returns true

        val viewModel = createViewModel()
        viewModel.onNotificationTimeSelected(9, 15)
        advanceUntilIdle()

        verify { mockNotificationScheduler.scheduleDaily(9, 15) }
    }

    @Test
    fun `onNotificationTimeSelected when notifications disabled then does not schedule`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(defaultSetting) // notificationEnabled = false

        val viewModel = createViewModel()
        viewModel.onNotificationTimeSelected(9, 15)
        advanceUntilIdle()

        verify(exactly = 0) { mockNotificationScheduler.scheduleDaily(any(), any()) }
    }

    // endregion

    // region saveSettings Tests

    @Test
    fun `saveSettings emits snackbar and NavigateBack events`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiEvents.test {
            viewModel.saveSettings()
            advanceUntilIdle()
            val snackBar = awaitItem()
            assertTrue(snackBar is SettingUiEvent.ShowSnackBar)
            assertEquals("Test String", (snackBar as SettingUiEvent.ShowSnackBar).message)
            assertEquals(SettingUiEvent.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region onNotificationPermissionResult Tests

    @Test
    fun `onNotificationPermissionResult granted then schedules and persists true`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(defaultSetting)

        val viewModel = createViewModel()
        viewModel.onNotificationPermissionResult(granted = true)
        advanceUntilIdle()

        verify { mockNotificationScheduler.scheduleDaily(any(), any()) }
        coVerify { mockLocalDataManager.saveUserSetting(match { it.notificationEnabled }) }
    }

    @Test
    fun `onNotificationPermissionResult denied then persists false and emits snackbar`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiEvents.test {
            viewModel.onNotificationPermissionResult(granted = false)
            advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is SettingUiEvent.ShowSnackBar)
            assertEquals("Test String", (event as SettingUiEvent.ShowSnackBar).message)
            cancelAndIgnoreRemainingEvents()
        }
        coVerify { mockLocalDataManager.saveUserSetting(match { !it.notificationEnabled }) }
    }

    @Test
    fun `onNotificationPermissionResult denied then does not schedule`() = runTest {
        val viewModel = createViewModel()
        viewModel.onNotificationPermissionResult(granted = false)
        advanceUntilIdle()

        verify(exactly = 0) { mockNotificationScheduler.scheduleDaily(any(), any()) }
    }

    // endregion
}
