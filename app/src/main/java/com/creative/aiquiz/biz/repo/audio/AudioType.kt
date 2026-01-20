package com.creative.aiquiz.biz.repo.audio

/**
 * Created by dan on 16/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * Sealed class representing all audio types in the game.
 * 
 * SoundEffect: Short sounds played via SoundPool (low latency ~10-50ms)
 * BackgroundMusic: Long looping music played via MediaPlayer
 */
sealed class AudioType {
    
    /**
     * Game sound effects (played via SoundPool)
     * Each sound maps to a raw resource file
     */
    sealed class SoundEffect(val resourceName: String) : AudioType() {
        // UI Sounds
        data object ButtonClick : SoundEffect("button_click")
        
        // Answer Sounds
        data object AnswerSelected : SoundEffect("answer_selected")
        data object AnswerCorrect : SoundEffect("answer_correct")
        data object AnswerWrong : SoundEffect("answer_wrong")
        
        // Lifeline Sounds
        data object LifelineUsed : SoundEffect("lifeline_used")
        
        // Timer Sounds
        data object TimerWarning : SoundEffect("timer_warning")
        
        // Game Result Sounds
        data object Victory : SoundEffect("victory")
        data object GameOver : SoundEffect("game_over")
    }
    
    /**
     * Background music (played via MediaPlayer)
     * Continuous looping music throughout the app
     */
    sealed class BackgroundMusic(val resourceName: String) : AudioType() {
        data object GameMusic : BackgroundMusic("background_music")
    }
}
