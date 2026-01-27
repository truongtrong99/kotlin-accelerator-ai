package com.creative.aiquiz.data.repo.audio

import kotlinx.coroutines.flow.Flow

interface AudioManager {

    val isSoundEnabled: Flow<Boolean>

    val isMusicEnabled: Flow<Boolean>

    suspend fun initialize()

    suspend fun playSoundEffect(soundEffect: AudioType.SoundEffect)

    /**
     * Start or switch to specified background music track.
     * If same track is already playing, does nothing.
     * If different track, stops current and starts new one.
     */
    suspend fun startBackgroundMusic(music: AudioType.BackgroundMusic = AudioType.BackgroundMusic.GameMusic)

    suspend fun stopBackgroundMusic()

    suspend fun pauseBackgroundMusic()

    suspend fun resumeBackgroundMusic()

    suspend fun setSoundEnabled(enabled: Boolean)

    suspend fun setMusicEnabled(enabled: Boolean)

    suspend fun release()
}
