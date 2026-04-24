package com.creative.aiquiz.feature.settings.viewmodel

import dev.drekt.core.SideEffectHandler
import kotlinx.coroutines.flow.MutableSharedFlow

class SettingUiEffectHandler(
    private val uiEvents: MutableSharedFlow<SettingUiEvent>,
) : SideEffectHandler<SettingEffect> {

    override suspend fun handle(effect: SettingEffect) {
        when (effect) {
            is SettingEffect.ShowSnackBar -> uiEvents.emit(SettingUiEvent.ShowSnackBar(effect.message))
            is SettingEffect.NavigateBack -> uiEvents.emit(SettingUiEvent.NavigateBack)
            is SettingEffect.RequestNotificationPermission -> uiEvents.emit(SettingUiEvent.RequestNotificationPermission)
        }
    }
}
