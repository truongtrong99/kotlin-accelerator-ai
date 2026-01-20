package com.creative.aiquiz.biz.repo.lifeline

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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
