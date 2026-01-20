package com.creative.aiquiz.ui.component.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.ui.component.avatar.MenuProfile
import com.creative.aiquiz.ui.theme.SpaceMassive
import com.creative.aiquiz.ui.theme.SpaceSmall

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun MenuUserPanel(modifier: Modifier, uiState: MenuUserPanelUiState, onAuthClick: () -> Unit) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpaceSmall),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MenuProfile(
            Modifier.fillMaxWidth().clickable(onClick = onAuthClick),
            uiState.userProfile
        )

        TotalRewardAmount(
            Modifier.fillMaxWidth().height(SpaceMassive),
            uiState.totalReward
        )
        TotalGamePlayed(
            Modifier.fillMaxWidth().height(SpaceMassive),
            uiState.totalGamesPlayed
        )
    }
}

@Preview
@Composable
fun MenuUserPanelGuestPreview() {
    MenuUserPanel(
        Modifier.padding(SpaceSmall),
        MenuUserPanelUiState(
            userProfile = UserProfileUiState(
                name = "Guest",
                level = "Lv. 1",
                avatarUrl = null,
                tier = UserProfileTier.MY_PROFILE.displayName,
                totalMoney = "$ 0",
                percentile = 0F
            ),
            totalReward = TotalEarnedRewardUiState(
                moneyAmount = 0
            ),
            totalGamesPlayed = TotalGamePlayedUiState(
                gamesPlayed = 0,
                questionCount = 0
            ),
        ), onAuthClick = {}
    )
}

@Preview
@Composable
fun MenuUserPanelAuthenticatedPreview() {
    MenuUserPanel(
        Modifier.padding(SpaceSmall),
        MenuUserPanelUiState(
            userProfile = UserProfileUiState(
                name = "John Doeeeeeeeeeeeeee",
                level = "Lv. 28",
                avatarUrl = null,
                tier = UserProfileTier.GOLD.displayName,
                totalMoney = "$ 1,250,000,000",
                percentile = 0.92F
            ),
            totalReward = TotalEarnedRewardUiState(
                moneyAmount = 1245000000
            ),
            totalGamesPlayed = TotalGamePlayedUiState(
                gamesPlayed = 199,
                questionCount = 42
            ),
        ), onAuthClick = {}
    )
}
