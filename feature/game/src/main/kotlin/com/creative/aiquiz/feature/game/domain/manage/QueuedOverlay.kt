package com.creative.aiquiz.feature.game.domain.manage

data class QueuedOverlay(
    val overlay: GameUiOverlay,
    val timestamp: Long = System.currentTimeMillis()
)
