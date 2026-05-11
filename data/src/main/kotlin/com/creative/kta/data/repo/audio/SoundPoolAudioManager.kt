package com.creative.kta.data.repo.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.service.audio.AudioManager
import com.creative.kta.domain.service.audio.AudioType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber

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
    private var currentMusicType: AudioType.BackgroundMusic? = null
    // Track the desired music type even when stopped (for re-enabling settings)
    private var desiredMusicType: AudioType.BackgroundMusic? = null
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
            AudioType.SoundEffect.GameOver,
            AudioType.SoundEffect.QuestionOpening,
            AudioType.SoundEffect.LevelUp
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

    override suspend fun startBackgroundMusic(music: AudioType.BackgroundMusic) {
        // Always track desired music type for settings re-enable
        desiredMusicType = music

        if (!isMusicEnabled.first()) return

        // If same track already playing or paused, just resume if needed
        if (currentMusicType == music && backgroundMusicPlayer != null) {
            backgroundMusicPlayer?.let { player ->
                if (!player.isPlaying && isMusicPaused) {
                    player.start()
                    isMusicPaused = false
                }
            }
            return
        }

        // Different track requested - stop current and start new
        if (currentMusicType != null && currentMusicType != music) {
            stopBackgroundMusic()
        }

        // Initialize MediaPlayer with requested track
        val resourceId = getResourceId(music.resourceName)
        if (resourceId == 0) return

        try {
            backgroundMusicPlayer = MediaPlayer.create(context, resourceId).apply {
                isLooping = true
                setVolume(0.5f, 0.5f) // 50% volume for background music
                start()
            }
            currentMusicType = music
            isMusicPaused = false
        } catch (e: Exception) {
            Timber.w(e, "Failed to start background music")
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
        currentMusicType = null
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
            desiredMusicType?.let { startBackgroundMusic(it) }
        } else {
            // Pause instead of stop to preserve position
            pauseBackgroundMusic()
        }
    }

    override suspend fun release() {
        soundPool?.release()
        soundPool = null
        soundMap.clear()

        stopBackgroundMusic()
    }

    private fun getResourceId(resourceName: String): Int {
        return context.resources.getIdentifier(
            resourceName,
            "raw",
            context.packageName
        )
    }
}
