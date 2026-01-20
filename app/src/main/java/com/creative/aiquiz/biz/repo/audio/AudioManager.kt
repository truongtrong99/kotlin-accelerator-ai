package com.creative.aiquiz.biz.repo.audio

import kotlinx.coroutines.flow.Flow

/**
 * Created by dan on 16/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * Audio manager interface following SOLID principles.
 * 
 * Responsibilities:
 * - Play sound effects with low latency (SoundPool)
 * - Play/control background music (MediaPlayer)
 * - Respect user settings for sound/music toggles
 * - Manage audio lifecycle (load, release)
 * 
 * Implementation: SoundPoolAudioManager
 */
interface AudioManager {
    
    /**
     * Current sound enabled state (from settings)
     */
    val isSoundEnabled: Flow<Boolean>
    
    /**
     * Current music enabled state (from settings)
     */
    val isMusicEnabled: Flow<Boolean>
    
    /**
     * Initialize audio resources.
     * Must be called before playing any sounds.
     * Preloads all sound effects into memory for instant playback.
     */
    suspend fun initialize()
    
    /**
     * Play a sound effect (instant, low latency).
     * Respects isSoundEnabled setting.
     * 
     * @param soundEffect The sound effect to play
     */
    suspend fun playSoundEffect(soundEffect: AudioType.SoundEffect)
    
    /**
     * Start background music (looping).
     * Respects isMusicEnabled setting.
     */
    suspend fun startBackgroundMusic()
    
    /**
     * Stop background music.
     */
    suspend fun stopBackgroundMusic()
    
    /**
     * Pause background music (can be resumed).
     */
    suspend fun pauseBackgroundMusic()
    
    /**
     * Resume background music from pause.
     */
    suspend fun resumeBackgroundMusic()
    
    /**
     * Update sound enabled setting.
     * 
     * @param enabled True to enable sound effects
     */
    suspend fun setSoundEnabled(enabled: Boolean)
    
    /**
     * Update music enabled setting.
     * 
     * @param enabled True to enable background music
     */
    suspend fun setMusicEnabled(enabled: Boolean)
    
    /**
     * Release all audio resources.
     * Call when app is destroyed.
     */
    suspend fun release()
}
