package com.creative.aiquiz.ui.component.menu

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class RecentBadgeUiState(
    val id: String,
    val name: String,
    val rarity: String,
)

@Immutable
data class MenuUserPanelUiState(
    val userProfile: UserProfileUiState,
    val totalReward: TotalEarnedRewardUiState,
    val totalGamesPlayed: TotalGamePlayedUiState,
    val recentBadges: ImmutableList<RecentBadgeUiState> = persistentListOf(),
) {
    companion object {
        val DEFAULT = MenuUserPanelUiState(
            userProfile = UserProfileUiState.DefaultMyProfile,
            totalReward = TotalEarnedRewardUiState(moneyAmount = 0L),
            totalGamesPlayed = TotalGamePlayedUiState(gamesPlayed = 0, questionCount = 0),
        )
    }
}