package com.creative.aiquiz.feature.menu.viewmodel.handler

import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.feature.menu.viewmodel.MenuEffect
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
