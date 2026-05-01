package com.creative.aiquiz.feature.leaderboard.screen

import androidx.compose.runtime.Immutable
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal val sampleProfileList = listOf(
    UserProfileUiState("Alice", 10L, tier = UserProfileTier.GOLD, totalMoney = "$1500"),
    UserProfileUiState("Bob", 8L, tier = UserProfileTier.SILVER, totalMoney = "$1200"),
    UserProfileUiState("Charlie", 7L, tier = UserProfileTier.BRONZE, totalMoney = "$900"),
    UserProfileUiState("David", 5L, tier = UserProfileTier.NORMAL, totalMoney = "$600"),
    UserProfileUiState("Eve", 4L, tier = UserProfileTier.NORMAL, totalMoney = "$400"),
    UserProfileUiState("Frank", 3L, tier = UserProfileTier.NORMAL, totalMoney = "$300"),
    UserProfileUiState("Grace", 2L, tier = UserProfileTier.NORMAL, totalMoney = "$200"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
    UserProfileUiState("Heidi", 1L, tier = UserProfileTier.NORMAL, totalMoney = "$100"),
).toImmutableList()

internal val myProfile = UserProfileUiState(
    "You", 6L, tier = UserProfileTier.MY_PROFILE, totalMoney = "$750"
)
internal val sampleLeaderBoardListUiState = LeaderBoardListUiState(myProfile, sampleProfileList)

@Immutable
data class LeaderBoardListUiState(
    val myProfile: UserProfileUiState?,
    val topProfiles: ImmutableList<UserProfileUiState?>,
)
