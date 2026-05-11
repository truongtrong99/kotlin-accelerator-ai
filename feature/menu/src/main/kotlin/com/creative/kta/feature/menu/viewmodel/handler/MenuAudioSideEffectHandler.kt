package com.creative.kta.feature.menu.viewmodel.handler

import com.creative.kta.domain.service.audio.AudioManager
import com.creative.kta.domain.service.audio.AudioType
import com.creative.kta.feature.menu.viewmodel.MenuEffect
import dev.drekt.core.SideEffectHandler

class MenuAudioSideEffectHandler(
    private val audioManager: AudioManager,
) : SideEffectHandler<MenuEffect> {

    override suspend fun handle(effect: MenuEffect) {
        when (effect) {
            is MenuEffect.PlayButtonClick -> audioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick)
            is MenuEffect.StartBackgroundMusic -> audioManager.startBackgroundMusic(AudioType.BackgroundMusic.MenuMusic)
            else -> Unit
        }
    }
}
