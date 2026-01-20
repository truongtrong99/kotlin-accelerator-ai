package com.creative.aiquiz.ui.launcher.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.R
import com.creative.aiquiz.biz.util.toMoneyDisplay
import com.creative.aiquiz.biz.manage.user.UserProfile
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.component.menu.MenuTopCompose
import com.creative.aiquiz.ui.component.menu.MenuUserPanel
import com.creative.aiquiz.ui.component.menu.MenuUserPanelUiState
import com.creative.aiquiz.ui.component.menu.TotalEarnedRewardUiState
import com.creative.aiquiz.ui.component.menu.TotalGamePlayedUiState
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.theme.Black
import com.creative.aiquiz.ui.theme.Purple700
import com.creative.aiquiz.ui.theme.SpaceLarge
import com.creative.aiquiz.ui.theme.SpaceXXXL
import com.creative.aiquiz.ui.theme.White

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
internal fun MenuScreenContent(
    modifier: Modifier = Modifier,
    uiState: MenuUiState,
    onStartGameClick: () -> Unit = {},
    onLeaderboardClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAuthClick: () -> Unit = {}
) {
    val isLoading = uiState.isLoading
    val userProfile: UserProfile = uiState.userProfile

    val levelText = stringResource(R.string.lv, userProfile.level)
    val formattedMoney = remember(userProfile.totalMoneyWon) {
        userProfile.totalMoneyWon.toMoneyDisplay()
    }
    val menuUserPanelUiState = remember(userProfile, levelText, formattedMoney) {
        MenuUserPanelUiState(
            userProfile = UserProfileUiState(
                name = userProfile.name,
                level = levelText,
                avatarUrl = userProfile.avatarUrl,
                tier = UserProfileTier.MY_PROFILE.displayName,
                percentile = userProfile.percentage,
                totalMoney = formattedMoney,
                badgeType = userProfile.rank.badgeType
            ),
            totalReward = TotalEarnedRewardUiState(
                moneyAmount = userProfile.totalMoneyWon
            ),
            totalGamesPlayed = TotalGamePlayedUiState(
                gamesPlayed = userProfile.totalGamesPlayed.toInt(),
                questionCount = userProfile.totalQuestionCount.toInt()
            )
        )
    }

    Box(modifier) {
        UniversalBackground(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.align(Alignment.TopCenter)) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                MenuTopCompose(
                    Modifier.fillMaxWidth().padding(horizontal = SpaceLarge),
                    onLeaderboardClick = onLeaderboardClick,
                    onSettingsClick = onSettingsClick
                )
            }

            // Profile is single source of truth - already contains correct name/avatar
            MenuUserPanel(
                Modifier.align(Alignment.Center)
                    .padding(horizontal = SpaceLarge)
                    .offset(y = -SpaceXXXL),
                menuUserPanelUiState,
                onAuthClick = onAuthClick
            )

            Column(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                val loadingText = stringResource(R.string.loading)
                val startGameText = stringResource(R.string.start_game)
                val buttonUiState = remember(isLoading) {
                    QzdsGameButtonUiState(
                        text = (if (isLoading) loadingText else startGameText).uppercase(),
                        color = Purple700,
                        textGlow = true,
                        isEnable = !isLoading
                    )
                }
                QzdsGameButton(
                    Modifier.width(342.dp)
                        .height(60.dp)
                        .offset(y = -SpaceLarge),
                    buttonUiState,
                    onClick = onStartGameClick
                )
                Spacer(Modifier.size(SpaceLarge))
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.systemBars))
            }

            // Loading indicator overlay
            if (isLoading) {
                val loadingDescription = stringResource(R.string.loading)
                Box(
                    modifier = Modifier.fillMaxSize().background(color = Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = White,
                        modifier = Modifier.semantics { contentDescription = loadingDescription }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MenuScreenContentPreview() {
    MenuScreenContent(
        modifier = Modifier.fillMaxSize(),
        uiState = MenuUiState(
            isLoading = false,
            userProfile = UserProfile(
                name = "Nguyễn Văn A",
                level = 15,
                currentExp = 750,
                percentage = 0.75f,
                rank = com.creative.aiquiz.biz.level.Rank.GRADUATE,
                totalGamesPlayed = 42,
                totalQuestionCount = 315,
                totalMoneyWon = 2_500_000,
                avatarUrl = ""
            )
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun MenuScreenContentLoadingPreview() {
    MenuScreenContent(
        modifier = Modifier.fillMaxSize(),
        uiState = MenuUiState(
            isLoading = true,
            userProfile = UserProfile.createDefault()
        ),
    )
}
