package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import dev.drekt.core.SideEffectHandler
import com.creative.aiquiz.feature.game.viewmodel.GameEvent
import kotlinx.coroutines.flow.MutableSharedFlow

class NavigationSideEffectHandler(
    private val gameEvents: MutableSharedFlow<GameEvent>,
) : SideEffectHandler<GameSideEffect> {

    override suspend fun handle(effect: GameSideEffect) {
        when (effect) {
            GameSideEffect.NavigateToMenu -> gameEvents.emit(GameEvent.NavigateToMenu)
            is GameSideEffect.ShareText -> gameEvents.emit(GameEvent.ShareResult(effect.text))
            else -> Unit
        }
    }
}
