package com.creative.aiquiz.ui.component.menu

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.core.R
import com.creative.aiquiz.core.ui.BadgeType
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Stable
data class UserProfileUiState(
    val name: String,
    val level: Long,
    val percentile: Float = 1F,
    val avatarUrl: String? = null,
    val tier: UserProfileTier,
    val totalMoney: String,
    val badgeType: BadgeType = BadgeType.NORMAL
) {
    companion object {
        val DefaultMyProfile = UserProfileUiState(
            name = "You",
            level = 1L,
            tier = UserProfileTier.MY_PROFILE,
            totalMoney = "$0"
        )
    }
}

@Stable
enum class UserProfileTier(
    val displayName: String,
    val borderColors: ImmutableList<Color>,
    val backgroundColors: ImmutableList<Color>,
    val medalIcon: Int,
) {
    MY_PROFILE(
        displayName = "MY_PROFILE",
        borderColors = persistentListOf(QzdsPrimitiveColors.Mint500, QzdsPrimitiveColors.Blue500),
        backgroundColors = persistentListOf(QzdsPrimitiveColors.Green, QzdsPrimitiveColors.LimeGreen.copy(alpha = 0.5F), QzdsPrimitiveColors.Transparent),
        medalIcon = R.drawable.ic_medal_normal,
    ),
    GOLD(
        displayName = "GOLD",
        borderColors = persistentListOf(QzdsPrimitiveColors.Yellow600, QzdsPrimitiveColors.Yellow200, QzdsPrimitiveColors.Yellow900),
        backgroundColors = persistentListOf(QzdsPrimitiveColors.Scarlet, QzdsPrimitiveColors.Yellow700.copy(alpha = 0.3f), QzdsPrimitiveColors.Transparent),
        medalIcon = R.drawable.ic_medal_gold,
    ),
    SILVER(
        displayName = "SILVER",
        borderColors = persistentListOf(QzdsPrimitiveColors.Grey200, QzdsPrimitiveColors.White300),
        backgroundColors = persistentListOf(QzdsPrimitiveColors.Blue, QzdsPrimitiveColors.Mint500.copy(alpha = 0.42F), QzdsPrimitiveColors.Transparent),
        medalIcon = R.drawable.ic_medal_silver,
    ),
    BRONZE(
        displayName = "BRONZE",
        borderColors = persistentListOf(QzdsPrimitiveColors.Bronze, QzdsPrimitiveColors.BronzeDark),
        backgroundColors = persistentListOf(QzdsPrimitiveColors.Purple, QzdsPrimitiveColors.Fuchsia.copy(alpha = 0.42F), QzdsPrimitiveColors.Transparent),
        medalIcon = R.drawable.ic_medal_bron,
    ),
    NORMAL(
        displayName = "NORMAL",
        borderColors = persistentListOf(QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveColors.White.copy(alpha = 0.1F)),
        backgroundColors = persistentListOf(QzdsPrimitiveColors.Purple100.copy(alpha = 0.1F), QzdsPrimitiveColors.Transparent),
        medalIcon = R.drawable.ic_medal_normal,
    )
}
