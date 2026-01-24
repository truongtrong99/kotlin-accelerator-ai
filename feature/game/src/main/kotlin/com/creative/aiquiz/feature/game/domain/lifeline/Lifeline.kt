package com.creative.aiquiz.feature.game.domain.lifeline

enum class LifelineType {
    FIFTY_FIFTY,
    AUDIENCE_POLL,
    AI_ASSISTANT,
}

data class LifelineState(
    val type: LifelineType,
    val isUsed: Boolean = false,
    val isAvailable: Boolean = true
) {
    fun canBeUsed(): Boolean = isAvailable && !isUsed
    fun markAsUsed(): LifelineState = copy(isUsed = true)
}
