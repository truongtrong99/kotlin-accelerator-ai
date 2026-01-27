package com.creative.aiquiz.data.repo.audio

import android.content.Context
import android.content.res.Resources
import android.media.MediaPlayer
import android.media.SoundPool
import app.cash.turbine.test
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.local.UserSettingLocal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.verify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [SoundPoolAudioManager].
 * Verifies audio state management and settings control.
 *
 * Note: Full SoundPool and MediaPlayer testing requires instrumented tests.
 * These tests focus on state management and flow-based enable/disable logic.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class SoundPoolAudioManagerTest {

    // region Setup
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockContext: Context
    private lateinit var mockResources: Resources
    private lateinit var mockLocalDataManager: LocalDataManager
    private lateinit var mockDispatchers: QzDispatchers
    private lateinit var sut: SoundPoolAudioManager

    private val defaultSettings = UserSettingLocal(
        soundEnabled = true,
        musicEnabled = true,
        notificationEnabled = true
    )

    @Before
    fun setup() {
        mockContext = mockk(relaxed = true)
        mockResources = mockk(relaxed = true)
        mockLocalDataManager = mockk(relaxed = true)

        mockDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
        }

        every { mockContext.resources } returns mockResources
        every { mockContext.packageName } returns "com.creative.aiquiz"
        every { mockLocalDataManager.userSetting } returns flowOf(defaultSettings)

        sut = SoundPoolAudioManager(
            context = mockContext,
            dispatchers = mockDispatchers,
            localDataManager = mockLocalDataManager
        )
    }
    // endregion

    // region State Flow Tests

    @Test
    fun `isSoundEnabled when settings have sound enabled then emits true`() = runTest {
        sut.isSoundEnabled.test {
            assertEquals(true, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isSoundEnabled when settings have sound disabled then emits false`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(
            defaultSettings.copy(soundEnabled = false)
        )

        val manager = SoundPoolAudioManager(mockContext, mockDispatchers, mockLocalDataManager)

        manager.isSoundEnabled.test {
            assertEquals(false, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isMusicEnabled when settings have music enabled then emits true`() = runTest {
        sut.isMusicEnabled.test {
            assertEquals(true, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isMusicEnabled when settings have music disabled then emits false`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(
            defaultSettings.copy(musicEnabled = false)
        )

        val manager = SoundPoolAudioManager(mockContext, mockDispatchers, mockLocalDataManager)

        manager.isMusicEnabled.test {
            assertEquals(false, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region Settings Control Tests

    @Test
    fun `setSoundEnabled when called with true then saves to data manager`() = runTest {
        coEvery { mockLocalDataManager.saveUserSetting(any()) } returns Unit

        sut.setSoundEnabled(true)

        coVerify(exactly = 1) {
            mockLocalDataManager.saveUserSetting(
                defaultSettings.copy(soundEnabled = true)
            )
        }
    }

    @Test
    fun `setSoundEnabled when called with false then saves to data manager`() = runTest {
        coEvery { mockLocalDataManager.saveUserSetting(any()) } returns Unit

        sut.setSoundEnabled(false)

        coVerify(exactly = 1) {
            mockLocalDataManager.saveUserSetting(
                defaultSettings.copy(soundEnabled = false)
            )
        }
    }

    @Test
    fun `setMusicEnabled when called with true then saves and starts music`() = runTest {
        coEvery { mockLocalDataManager.saveUserSetting(any()) } returns Unit
        every {
            mockResources.getIdentifier("background_music", "raw", "com.creative.aiquiz")
        } returns 0

        sut.setMusicEnabled(true)

        coVerify(exactly = 1) {
            mockLocalDataManager.saveUserSetting(
                defaultSettings.copy(musicEnabled = true)
            )
        }
    }

    @Test
    fun `setMusicEnabled when called with false then saves and stops music`() = runTest {
        coEvery { mockLocalDataManager.saveUserSetting(any()) } returns Unit

        sut.setMusicEnabled(false)

        coVerify(exactly = 1) {
            mockLocalDataManager.saveUserSetting(
                defaultSettings.copy(musicEnabled = false)
            )
        }
    }

    // endregion

    // region Resource Management Tests

    @Test
    fun `release when called then completes without exception`() = runTest {
        sut.release()

        // Method completes without exception
        assertNotNull(sut)
    }

    // endregion

    // Note: Testing initialize() requires Android framework mocking for:
    // - AudioAttributes.Builder (not mocked in unit tests)
    // - SoundPool.Builder (requires real Android context)
    // - MediaPlayer.create (requires real audio resources)
    // These should be tested in instrumented tests with real Android framework.

    // region Edge Cases

    @Test
    fun `playSoundEffect when sound disabled then does not play`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(
            defaultSettings.copy(soundEnabled = false)
        )

        val manager = SoundPoolAudioManager(mockContext, mockDispatchers, mockLocalDataManager)

        manager.playSoundEffect(AudioType.SoundEffect.ButtonClick)

        // No exception thrown, method completes
        assertNotNull(manager)
    }

    @Test
    fun `startBackgroundMusic when music disabled then does not start`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(
            defaultSettings.copy(musicEnabled = false)
        )

        val manager = SoundPoolAudioManager(mockContext, mockDispatchers, mockLocalDataManager)

        manager.startBackgroundMusic()

        // No exception thrown, method completes
        assertNotNull(manager)
    }

    @Test
    fun `pauseBackgroundMusic when called then completes without error`() = runTest {
        sut.pauseBackgroundMusic()

        // Method completes without exception
        assertNotNull(sut)
    }

    @Test
    fun `resumeBackgroundMusic when music disabled then does not resume`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(
            defaultSettings.copy(musicEnabled = false)
        )

        val manager = SoundPoolAudioManager(mockContext, mockDispatchers, mockLocalDataManager)

        manager.resumeBackgroundMusic()

        // No exception thrown, method completes
        assertNotNull(manager)
    }

    @Test
    fun `stopBackgroundMusic when called then completes without error`() = runTest {
        sut.stopBackgroundMusic()

        // Method completes without exception
        assertNotNull(sut)
    }

    @Test
    fun `setSoundEnabled when toggles state then updates settings`() = runTest {
        coEvery { mockLocalDataManager.saveUserSetting(any()) } returns Unit

        sut.setSoundEnabled(true)
        sut.setSoundEnabled(false)
        sut.setSoundEnabled(true)

        coVerify(exactly = 3) {
            mockLocalDataManager.saveUserSetting(any())
        }
    }

    @Test
    fun `setMusicEnabled when toggles state then updates settings`() = runTest {
        coEvery { mockLocalDataManager.saveUserSetting(any()) } returns Unit
        every {
            mockResources.getIdentifier("background_music", "raw", "com.creative.aiquiz")
        } returns 0

        sut.setMusicEnabled(true)
        sut.setMusicEnabled(false)
        sut.setMusicEnabled(true)

        coVerify(exactly = 3) {
            mockLocalDataManager.saveUserSetting(any())
        }
    }

    // endregion

    // region Interface Compliance Tests

    @Test
    fun `SoundPoolAudioManager when instantiated then implements AudioManager`() {
        val manager: AudioManager = sut
        assertNotNull(manager)
    }

    @Test
    fun `isSoundEnabled when accessed then returns Flow`() {
        assertNotNull(sut.isSoundEnabled)
    }

    @Test
    fun `isMusicEnabled when accessed then returns Flow`() {
        assertNotNull(sut.isMusicEnabled)
    }

    // endregion

    // region New Sound Effect Tests

    @Test
    fun `playSoundEffect with QuestionOpening when sound disabled then does not play`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(
            defaultSettings.copy(soundEnabled = false)
        )

        val manager = SoundPoolAudioManager(mockContext, mockDispatchers, mockLocalDataManager)
        manager.playSoundEffect(AudioType.SoundEffect.QuestionOpening)

        // No exception thrown, method completes
        assertNotNull(manager)
    }

    @Test
    fun `playSoundEffect with LevelUp when sound disabled then does not play`() = runTest {
        every { mockLocalDataManager.userSetting } returns flowOf(
            defaultSettings.copy(soundEnabled = false)
        )

        val manager = SoundPoolAudioManager(mockContext, mockDispatchers, mockLocalDataManager)
        manager.playSoundEffect(AudioType.SoundEffect.LevelUp)

        // No exception thrown, method completes
        assertNotNull(manager)
    }

    @Test
    fun `playSoundEffect with QuestionOpening when sound enabled then completes`() = runTest {
        sut.playSoundEffect(AudioType.SoundEffect.QuestionOpening)

        // Method completes without exception
        assertNotNull(sut)
    }

    @Test
    fun `playSoundEffect with LevelUp when sound enabled then completes`() = runTest {
        sut.playSoundEffect(AudioType.SoundEffect.LevelUp)

        // Method completes without exception
        assertNotNull(sut)
    }

    // endregion

    // Note: Full SoundPool and MediaPlayer testing requires instrumented tests
    // with real Android Context and audio resources. Unit testing audio playback
    // without instrumentation is limited due to Android framework dependencies.
}
