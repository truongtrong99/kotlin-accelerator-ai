package com.creative.aiquiz.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.creative.aiquiz.ui.launcher.leaderboard.LeaderBoardScreen
import kotlinx.serialization.Serializable

@Serializable
data object LeaderboardRouteData

fun NavController.navigateToLeaderboard(navOptions: NavOptions? = null) {
    navigate(route = LeaderboardRouteData, navOptions = navOptions)
}

fun NavGraphBuilder.leaderboardScreen(
    onNavigateBack: () -> Unit,
) {
    composable<LeaderboardRouteData> {
        LeaderBoardScreen(
            onNavigateBack = onNavigateBack,
            modifier = Modifier.fillMaxSize()
        )
    }
}
