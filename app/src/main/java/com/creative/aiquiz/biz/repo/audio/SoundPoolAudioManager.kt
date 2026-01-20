package com.creative.aiquiz.biz.repo.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Created by dan on 16/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * SoundPool-based audio manager implementation for low-latency game audio.
 *
 * Architecture:
 * - SoundPool: Handles short sound effects (<5s) with ~10-50ms latency
 * - MediaPlayer: Handles long background music with looping
 * - LocalDataManager: Persists sound/music enabled settings
 *
 * Features:
 * - Preloads all sounds at initialization for instant playback
 * - Respects user settings (sound/music toggles)
 * - Auto-syncs settings with DataStore for persistence
 * - Thread-safe with coroutines
 * - Automatic resource cleanup
 *
 * @param context Android application context for resource access
 * @param dispatchers Coroutine dispatchers for testability
 * @param localDataManager Data persistence for audio settings
 */
class SoundPoolAudioManager(
    private val context: Context,
    private val dispatchers: QzDispatchers,
    private val localDataManager: LocalDataManager
) : AudioManager {

    // ========== State Management ==========

    override val isSoundEnabled: Flow<Boolean> = localDataManager.userSetting.map {
        it.soundEnabled
    }

    override val isMusicEnabled: Flow<Boolean> = localDataManager.userSetting.map {
        it.musicEnabled
    }

    // ========== SoundPool Setup ==========

    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<AudioType.SoundEffect, Int>()

    // ========== MediaPlayer Setup ==========

    private var backgroundMusicPlayer: MediaPlayer? = null
    private var isMusicPaused = false

    // ========== Initialization ==========

    override suspend fun initialize() = withContext(dispatchers.io) {
        initializeSoundPool()
        loadAllSounds()
    }

    private fun initializeSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5) // Max 5 simultaneous sounds
            .setAudioAttributes(audioAttributes)
            .build()
    }

    private fun loadAllSounds() {
        // Load all sound effects into memory
        listOf(
            AudioType.SoundEffect.ButtonClick,
            AudioType.SoundEffect.AnswerSelected,
            AudioType.SoundEffect.AnswerCorrect,
            AudioType.SoundEffect.AnswerWrong,
            AudioType.SoundEffect.LifelineUsed,
            AudioType.SoundEffect.TimerWarning,
            AudioType.SoundEffect.Victory,
            AudioType.SoundEffect.GameOver
        ).forEach { soundEffect ->
            val resourceId = getResourceId(soundEffect.resourceName)
            if (resourceId != 0) {
                val soundId = soundPool?.load(context, resourceId, 1)
                if (soundId != null && soundId != 0) {
                    soundMap[soundEffect] = soundId
                }
            }
        }
    }

    // ========== Sound Effect Playback ==========

    override suspend fun playSoundEffect(soundEffect: AudioType.SoundEffect) {
        if (!isSoundEnabled.first()) return

        val soundId = soundMap[soundEffect] ?: return
        soundPool?.play(
            soundId,
            1.0f, // Left volume
            1.0f, // Right volume
            1,    // Priority
            0,    // Loop (0 = no loop)
            1.0f  // Playback rate
        )
    }

    // ========== Background Music Control ==========

    override suspend fun startBackgroundMusic() {
        if (!isMusicEnabled.first()) return

        if (backgroundMusicPlayer != null) {
            // Already initialized
            if (!backgroundMusicPlayer!!.isPlaying) {
                backgroundMusicPlayer?.start()
            }
            return
        }

        // Initialize MediaPlayer
        val resourceId = getResourceId("background_music")
        if (resourceId == 0) return

        try {
            backgroundMusicPlayer = MediaPlayer.create(context, resourceId).apply {
                isLooping = true
                setVolume(0.5f, 0.5f) // 50% volume for background music
                start()
            }
            isMusicPaused = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun stopBackgroundMusic() {
        backgroundMusicPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            reset()
            release()
        }
        backgroundMusicPlayer = null
        isMusicPaused = false
    }

    override suspend fun pauseBackgroundMusic() {
        backgroundMusicPlayer?.apply {
            if (isPlaying) {
                pause()
                isMusicPaused = true
            }
        }
    }

    override suspend fun resumeBackgroundMusic() {
        if (isMusicEnabled.first() && isMusicPaused) {
            backgroundMusicPlayer?.start()
            isMusicPaused = false
        }
    }

    // ========== Settings Control ==========

    override suspend fun setSoundEnabled(enabled: Boolean) {
        val currentSettings = localDataManager.userSetting.first()
        localDataManager.saveUserSetting(
            currentSettings.copy(soundEnabled = enabled)
        )
    }

    override suspend fun setMusicEnabled(enabled: Boolean) {
        val currentSettings = localDataManager.userSetting.first()
        localDataManager.saveUserSetting(
            currentSettings.copy(musicEnabled = enabled)
        )

        if (enabled) {
            startBackgroundMusic()
        } else {
            stopBackgroundMusic()
        }
    }

    // ========== Resource Management ==========

    override suspend fun release() {
        soundPool?.release()
        soundPool = null
        soundMap.clear()

        stopBackgroundMusic()
    }

    // ========== Helper Methods ==========

    private fun getResourceId(resourceName: String): Int {
        return context.resources.getIdentifier(
            resourceName,
            "raw",
            context.packageName
        )
    }
}
