package com.creative.kta.feature.menu.viewmodel.handler

import com.creative.kta.feature.menu.viewmodel.MenuDialogQueueController
import com.creative.kta.feature.menu.viewmodel.MenuEffect
import dev.drekt.core.SideEffectHandler

internal class MenuDialogSideEffectHandler(
    private val dialogController: MenuDialogQueueController,
) : SideEffectHandler<MenuEffect> {

    override suspend fun handle(effect: MenuEffect) {
        when (effect) {
            is MenuEffect.EnqueueDialog -> dialogController.enqueue(effect.dialog)
            is MenuEffect.ShowDialogNow -> dialogController.showNow(effect.dialog)
            is MenuEffect.DismissDialog -> dialogController.dismissCurrent()
            is MenuEffect.UpdateDialog -> dialogController.updateCurrent(effect.dialog)
            else -> Unit
        }
    }
}
