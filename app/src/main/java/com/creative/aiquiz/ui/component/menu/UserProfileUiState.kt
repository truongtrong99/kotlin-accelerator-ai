package com.creative.aiquiz.ui.component.menu

import com.creative.aiquiz.biz.level.BadgeType

/**
 * Created by dan on 27/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class UserProfileUiState(
    val name: String,
    val level: String,
    val percentile: Float = 1F,
    val avatarUrl: String? = null,
    val tier: String,
    val totalMoney: String,
    val badgeType: BadgeType = BadgeType.NORMAL
)

enum class UserProfileTier(val displayName: String) {
    MY_PROFILE("MY_PROFILE"),
    GOLD("GOLD"),
    SILVER("SILVER"),
    BRONZE("BRONZE"),
    NORMAL("NORMAL")
}
