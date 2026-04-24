package com.creative.aiquiz.feature.menu.viewmodel.handler

import com.creative.aiquiz.feature.menu.viewmodel.MenuDialogQueueController
import com.creative.aiquiz.feature.menu.viewmodel.MenuEffect
import dev.drekt.core.SideEffectHandler

internal class MenuDialogSideEffectHandler(
    private val dialogController: MenuDialogQueueController,
) : SideEffectHandler<MenuEffect> {

    override suspend fun handle(effect: MenuEffect) {
        when (effect) {
            is MenuEffect.EnqueueDialog -> dialogController.enqueue(effect.dialog)
            is MenuEffect.DismissDialog -> dialogController.dismissCurrent()
            is MenuEffect.UpdateDialog -> dialogController.updateCurrent(effect.dialog)
            else -> Unit
        }
    }
}
