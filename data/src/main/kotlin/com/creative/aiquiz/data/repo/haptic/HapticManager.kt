package com.creative.aiquiz.data.repo.haptic

import kotlinx.coroutines.flow.Flow

interface HapticManager {
    val isHapticEnabled: Flow<Boolean>
    fun playHaptic(type: HapticType)
    suspend fun setHapticEnabled(enabled: Boolean)
}
