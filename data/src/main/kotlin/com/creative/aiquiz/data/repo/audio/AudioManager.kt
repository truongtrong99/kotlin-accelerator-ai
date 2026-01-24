package com.creative.aiquiz.data.repo.audio

import kotlinx.coroutines.flow.Flow

interface AudioManager {

    val isSoundEnabled: Flow<Boolean>

    val isMusicEnabled: Flow<Boolean>

    suspend fun initialize()

    suspend fun playSoundEffect(soundEffect: AudioType.SoundEffect)

    suspend fun startBackgroundMusic()

    suspend fun stopBackgroundMusic()

    suspend fun pauseBackgroundMusic()

    suspend fun resumeBackgroundMusic()

    suspend fun setSoundEnabled(enabled: Boolean)

    suspend fun setMusicEnabled(enabled: Boolean)

    suspend fun release()
}
