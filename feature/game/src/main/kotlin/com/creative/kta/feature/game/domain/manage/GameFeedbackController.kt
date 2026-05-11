package com.creative.kta.feature.game.domain.manage

import com.creative.kta.domain.service.audio.AudioManager
import com.creative.kta.domain.service.audio.AudioType
import com.creative.kta.domain.service.haptic.HapticManager
import com.creative.kta.domain.service.haptic.HapticType

/**
 * Centralizes all audio and haptic feedback for game events.
 * Called on-demand by ViewModel — no flow observers.
 */
class GameFeedbackController(
    private val audioManager: AudioManager,
    private val hapticManager: HapticManager,
) {
    private val firedTimerThresholds = mutableSetOf<Int>()

    fun resetTimerThresholds() {
        firedTimerThresholds.clear()
    }

    // region Game lifecycle feedback

    suspend fun onQuestionOpening(isLevelUp: Boolean) {
        resetTimerThresholds()
        audioManager.playSoundEffect(AudioType.SoundEffect.QuestionOpening)
        if (isLevelUp) {
            audioManager.playSoundEffect(AudioType.SoundEffect.LevelUp)
            hapticManager.playHaptic(HapticType.LevelUp)
        }
    }

    suspend fun onAnswerCorrect() {
        audioManager.playSoundEffect(AudioType.SoundEffect.AnswerCorrect)
        hapticManager.playHaptic(HapticType.AnswerCorrect)
    }

    suspend fun onAnswerWrong() {
        audioManager.playSoundEffect(AudioType.SoundEffect.AnswerWrong)
        hapticManager.playHaptic(HapticType.AnswerWrong)
    }

    fun onCorrectAnswerReveal() {
        hapticManager.playHaptic(HapticType.CorrectAnswerReveal)
    }

    suspend fun onGameOver() {
        audioManager.playSoundEffect(AudioType.SoundEffect.GameOver)
        hapticManager.playHaptic(HapticType.GameOver)
    }

    suspend fun onVictory() {
        audioManager.playSoundEffect(AudioType.SoundEffect.Victory)
        hapticManager.playHaptic(HapticType.Victory)
    }

    fun onMilestoneReached() {
        hapticManager.playHaptic(HapticType.MilestoneReached)
    }

    // endregion

    // region Timer tension feedback

    fun onTimerTick(secondsRemaining: Int) {
        if (secondsRemaining < 0) return
        when {
            secondsRemaining <= 3 && firedTimerThresholds.add(3) ->
                hapticManager.playHaptic(HapticType.TimerCritical)
            secondsRemaining <= 5 && firedTimerThresholds.add(5) ->
                hapticManager.playHaptic(HapticType.TimerCritical)
            secondsRemaining <= 10 && firedTimerThresholds.add(10) -> {
                // TimerWarning needs suspend for audio — called from non-suspend onTick
                // Haptic only here; audio handled separately if needed
                hapticManager.playHaptic(HapticType.TimerWarning)
            }
        }
    }

    // endregion

    // region User action feedback

    suspend fun onButtonClick() {
        audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
        hapticManager.playHaptic(HapticType.ButtonClick)
    }

    suspend fun onAnswerSelected() {
        audioManager.playSoundEffect(AudioType.SoundEffect.AnswerSelected)
        hapticManager.playHaptic(HapticType.AnswerSelected)
    }

    suspend fun onLifelineUsed() {
        audioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed)
        hapticManager.playHaptic(HapticType.LifelineUsed)
    }

    fun onWalkAwayConfirm() {
        hapticManager.playHaptic(HapticType.WalkAwayConfirm)
    }

    // endregion
}
