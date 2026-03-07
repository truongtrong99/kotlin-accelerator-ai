package com.creative.aiquiz.feature.leaderboard.screen

import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

val sampleProfileList = listOf(
    UserProfileUiState("Alice", "Lv.10", tier = UserProfileTier.GOLD.displayName, totalMoney = "$1500"),
    UserProfileUiState("Bob", "Lv.8", tier = UserProfileTier.SILVER.displayName, totalMoney = "$1200"),
    UserProfileUiState("Charlie", "Lv.7", tier = UserProfileTier.BRONZE.displayName, totalMoney = "$900"),
    UserProfileUiState("David", "Lv.5", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$600"),
    UserProfileUiState("Eve", "Lv.4", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$400"),
    UserProfileUiState("Frank", "Lv.3", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$300"),
    UserProfileUiState("Grace", "Lv.2", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$200"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
    UserProfileUiState("Heidi", "Lv.1", tier = UserProfileTier.NORMAL.displayName, totalMoney = "$100"),
).toImmutableList()

internal val myProfile = UserProfileUiState(
    "You", "Lv.6", tier = UserProfileTier.MY_PROFILE.displayName, totalMoney = "$750"
)
internal val sampleLeaderBoardListUiState = LeaderBoardListUiState(myProfile, sampleProfileList)

data class LeaderBoardListUiState(
    val myProfile: UserProfileUiState?,
    val topProfiles: ImmutableList<UserProfileUiState?>,
)
