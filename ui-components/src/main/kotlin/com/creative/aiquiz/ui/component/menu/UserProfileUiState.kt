package com.creative.aiquiz.ui.component.menu

import androidx.compose.runtime.Stable
import com.creative.aiquiz.core.ui.BadgeType

@Stable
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
