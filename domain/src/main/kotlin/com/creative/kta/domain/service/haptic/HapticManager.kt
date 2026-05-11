package com.creative.kta.domain.service.haptic

import kotlinx.coroutines.flow.Flow

interface HapticManager {
    val isHapticEnabled: Flow<Boolean>
    fun playHaptic(type: HapticType)
    suspend fun setHapticEnabled(enabled: Boolean)
}
