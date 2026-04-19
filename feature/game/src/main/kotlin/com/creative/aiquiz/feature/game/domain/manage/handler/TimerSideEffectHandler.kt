package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import dev.drekt.core.SideEffectHandler
import com.creative.aiquiz.feature.game.domain.util.GameTimer

class TimerSideEffectHandler(
    private val gameTimer: GameTimer,
    private val onTimerStart: (totalMs: Long) -> Unit,
    private val onTick: (remaining: Long) -> Unit,
    private val onTimerComplete: () -> Unit,
) : SideEffectHandler<GameSideEffect> {

    override suspend fun handle(effect: GameSideEffect) {
        when (effect) {
            is GameSideEffect.StartTimer -> {
                onTimerStart(effect.durationMs)
                gameTimer.start(
                    totalMillis = effect.durationMs,
                    onTick = onTick,
                    onComplete = onTimerComplete,
                )
            }
            GameSideEffect.PauseTimer -> gameTimer.pause()
            GameSideEffect.ResumeTimer -> gameTimer.resume()
            GameSideEffect.StopTimer -> gameTimer.stop()
            else -> Unit
        }
    }
}
