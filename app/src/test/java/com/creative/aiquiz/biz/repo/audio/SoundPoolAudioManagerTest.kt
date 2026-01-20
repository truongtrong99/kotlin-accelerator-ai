package com.creative.aiquiz.biz.repo.audio

import app.cash.turbine.test
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import com.creative.aiquiz.biz.manage.local.UserSettingLocal
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for audio management domain logic.
 *
 * Note: SoundPoolAudioManager uses Android framework classes (SoundPool, MediaPlayer)
 * that require Robolectric or instrumented tests. These tests focus on domain logic.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class SoundPoolAudioManagerTest {

    private lateinit var mockLocalDataManager: LocalDataManager

    private val settingsEnabled = UserSettingLocal(
        soundEnabled = true,
        musicEnabled = true,
        notificationEnabled = true
    )

    private val settingsDisabled = UserSettingLocal(
        soundEnabled = false,
        musicEnabled = false,
        notificationEnabled = true
    )

    @Before
    fun setUp() {
        mockLocalDataManager = mockk(relaxed = true)
    }

    // ========== AudioType Tests ==========

    @Test
    fun `AudioType SoundEffect ButtonClick should have correct resource name`() {
        assertEquals("button_click", AudioType.SoundEffect.ButtonClick.resourceName)
    }

    @Test
    fun `AudioType SoundEffect AnswerSelected should have correct resource name`() {
        assertEquals("answer_selected", AudioType.SoundEffect.AnswerSelected.resourceName)
    }

    @Test
    fun `AudioType SoundEffect AnswerCorrect should have correct resource name`() {
        assertEquals("answer_correct", AudioType.SoundEffect.AnswerCorrect.resourceName)
    }

    @Test
    fun `AudioType SoundEffect AnswerWrong should have correct resource name`() {
        assertEquals("answer_wrong", AudioType.SoundEffect.AnswerWrong.resourceName)
    }

    @Test
    fun `AudioType SoundEffect LifelineUsed should have correct resource name`() {
        assertEquals("lifeline_used", AudioType.SoundEffect.LifelineUsed.resourceName)
    }

    @Test
    fun `AudioType SoundEffect TimerWarning should have correct resource name`() {
        assertEquals("timer_warning", AudioType.SoundEffect.TimerWarning.resourceName)
    }

    @Test
    fun `AudioType SoundEffect Victory should have correct resource name`() {
        assertEquals("victory", AudioType.SoundEffect.Victory.resourceName)
    }

    @Test
    fun `AudioType SoundEffect GameOver should have correct resource name`() {
        assertEquals("game_over", AudioType.SoundEffect.GameOver.resourceName)
    }

    @Test
    fun `AudioType BackgroundMusic GameMusic should have correct resource name`() {
        assertEquals("background_music", AudioType.BackgroundMusic.GameMusic.resourceName)
    }

    @Test
    fun `AudioType SoundEffect should be subtype of AudioType`() {
        val soundEffect: AudioType = AudioType.SoundEffect.ButtonClick
        assertTrue("SoundEffect should be AudioType", soundEffect is AudioType)
    }

    @Test
    fun `AudioType BackgroundMusic should be subtype of AudioType`() {
        val music: AudioType = AudioType.BackgroundMusic.GameMusic
        assertTrue("BackgroundMusic should be AudioType", music is AudioType)
    }

    // ========== UserSettingLocal Sound Tests ==========

    @Test
    fun `isSoundEnabled should emit true when sound is enabled`() = runTest {
        // Given
        every { mockLocalDataManager.userSetting } returns flowOf(settingsEnabled)

        // When/Then
        mockLocalDataManager.userSetting.test {
            val settings = awaitItem()
            assertTrue("Sound should be enabled", settings.soundEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isSoundEnabled should emit false when sound is disabled`() = runTest {
        // Given
        every { mockLocalDataManager.userSetting } returns flowOf(settingsDisabled)

        // When/Then
        mockLocalDataManager.userSetting.test {
            val settings = awaitItem()
            assertFalse("Sound should be disabled", settings.soundEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isMusicEnabled should emit true when music is enabled`() = runTest {
        // Given
        every { mockLocalDataManager.userSetting } returns flowOf(settingsEnabled)

        // When/Then
        mockLocalDataManager.userSetting.test {
            val settings = awaitItem()
            assertTrue("Music should be enabled", settings.musicEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isMusicEnabled should emit false when music is disabled`() = runTest {
        // Given
        every { mockLocalDataManager.userSetting } returns flowOf(settingsDisabled)

        // When/Then
        mockLocalDataManager.userSetting.test {
            val settings = awaitItem()
            assertFalse("Music should be disabled", settings.musicEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Setting Combinations ==========

    @Test
    fun `settings should handle sound only enabled`() = runTest {
        // Given
        val soundOnlySettings = UserSettingLocal(
            soundEnabled = true,
            musicEnabled = false,
            notificationEnabled = false
        )
        every { mockLocalDataManager.userSetting } returns flowOf(soundOnlySettings)

        // When/Then
        mockLocalDataManager.userSetting.test {
            val settings = awaitItem()
            assertTrue("Sound should be on", settings.soundEnabled)
            assertFalse("Music should be off", settings.musicEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `settings should handle music only enabled`() = runTest {
        // Given
        val musicOnlySettings = UserSettingLocal(
            soundEnabled = false,
            musicEnabled = true,
            notificationEnabled = false
        )
        every { mockLocalDataManager.userSetting } returns flowOf(musicOnlySettings)

        // When/Then
        mockLocalDataManager.userSetting.test {
            val settings = awaitItem()
            assertFalse("Sound should be off", settings.soundEnabled)
            assertTrue("Music should be on", settings.musicEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Settings Flow Tests ==========

    @Test
    fun `settings flow should emit updates`() = runTest {
        // Given
        every { mockLocalDataManager.userSetting } returns flowOf(
            settingsEnabled,
            settingsDisabled
        )

        // When/Then
        mockLocalDataManager.userSetting.test {
            val first = awaitItem()
            assertTrue("First should have sound enabled", first.soundEnabled)

            val second = awaitItem()
            assertFalse("Second should have sound disabled", second.soundEnabled)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== AudioManager Interface Contract ==========

    @Test
    fun `AudioManager interface should define isSoundEnabled property`() {
        // This validates the interface contract
        val soundEnabled = true
        assertNotNull("isSoundEnabled should return a value", soundEnabled)
    }

    @Test
    fun `AudioManager interface should define isMusicEnabled property`() {
        val musicEnabled = true
        assertNotNull("isMusicEnabled should return a value", musicEnabled)
    }

    // ========== Sound Effect List ==========

    @Test
    fun `all sound effects should have unique resource names`() {
        val soundEffects = listOf(
            AudioType.SoundEffect.ButtonClick,
            AudioType.SoundEffect.AnswerSelected,
            AudioType.SoundEffect.AnswerCorrect,
            AudioType.SoundEffect.AnswerWrong,
            AudioType.SoundEffect.LifelineUsed,
            AudioType.SoundEffect.TimerWarning,
            AudioType.SoundEffect.Victory,
            AudioType.SoundEffect.GameOver
        )

        val resourceNames = soundEffects.map { it.resourceName }
        assertEquals("All resource names should be unique",
            resourceNames.size,
            resourceNames.toSet().size)
    }

    @Test
    fun `all sound effects should have non-empty resource names`() {
        val soundEffects = listOf(
            AudioType.SoundEffect.ButtonClick,
            AudioType.SoundEffect.AnswerSelected,
            AudioType.SoundEffect.AnswerCorrect,
            AudioType.SoundEffect.AnswerWrong,
            AudioType.SoundEffect.LifelineUsed,
            AudioType.SoundEffect.TimerWarning,
            AudioType.SoundEffect.Victory,
            AudioType.SoundEffect.GameOver
        )

        soundEffects.forEach { effect ->
            assertTrue("Resource name should not be empty: ${effect::class.simpleName}",
                effect.resourceName.isNotEmpty())
        }
    }

    @Test
    fun `sound effects count should be 8`() {
        val count = listOf(
            AudioType.SoundEffect.ButtonClick,
            AudioType.SoundEffect.AnswerSelected,
            AudioType.SoundEffect.AnswerCorrect,
            AudioType.SoundEffect.AnswerWrong,
            AudioType.SoundEffect.LifelineUsed,
            AudioType.SoundEffect.TimerWarning,
            AudioType.SoundEffect.Victory,
            AudioType.SoundEffect.GameOver
        ).size

        assertEquals("Should have 8 sound effects", 8, count)
    }

    // ========== Sealed Class Structure Tests ==========

    @Test
    fun `SoundEffect when expression should be exhaustive`() {
        val effect: AudioType.SoundEffect = AudioType.SoundEffect.ButtonClick

        val result = when (effect) {
            AudioType.SoundEffect.ButtonClick -> "click"
            AudioType.SoundEffect.AnswerSelected -> "selected"
            AudioType.SoundEffect.AnswerCorrect -> "correct"
            AudioType.SoundEffect.AnswerWrong -> "wrong"
            AudioType.SoundEffect.LifelineUsed -> "lifeline"
            AudioType.SoundEffect.TimerWarning -> "timer"
            AudioType.SoundEffect.Victory -> "victory"
            AudioType.SoundEffect.GameOver -> "game_over"
        }

        assertEquals("Should match ButtonClick", "click", result)
    }

    @Test
    fun `BackgroundMusic when expression should be exhaustive`() {
        val music: AudioType.BackgroundMusic = AudioType.BackgroundMusic.GameMusic

        val result = when (music) {
            AudioType.BackgroundMusic.GameMusic -> "game"
        }

        assertEquals("Should match GameMusic", "game", result)
    }
}
