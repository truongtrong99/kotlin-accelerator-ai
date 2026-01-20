package com.creative.aiquiz.ui.component.menu

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class MenuUserPanelUiState(
    val userProfile: UserProfileUiState,
    val totalReward: TotalEarnedRewardUiState,
    val totalGamesPlayed: TotalGamePlayedUiState,
)