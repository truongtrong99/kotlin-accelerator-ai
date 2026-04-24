package com.creative.aiquiz.feature.menu.viewmodel.handler

import com.creative.aiquiz.feature.menu.viewmodel.MenuEffect
import com.creative.aiquiz.feature.menu.viewmodel.MenuUiEvent
import dev.drekt.core.SideEffectHandler
import kotlinx.coroutines.flow.MutableSharedFlow

class MenuNavigationSideEffectHandler(
    private val uiEvents: MutableSharedFlow<MenuUiEvent>,
) : SideEffectHandler<MenuEffect> {

    override suspend fun handle(effect: MenuEffect) {
        when (effect) {
            is MenuEffect.NavigateToGame -> uiEvents.emit(
                MenuUiEvent.NavigateToGame(category = effect.category, isPractice = effect.isPractice)
            )
            is MenuEffect.ShowMessage -> uiEvents.emit(MenuUiEvent.Message(effect.message))
            else -> Unit
        }
    }
}
