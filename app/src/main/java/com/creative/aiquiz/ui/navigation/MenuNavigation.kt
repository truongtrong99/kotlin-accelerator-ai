package com.creative.aiquiz.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.creative.aiquiz.ui.launcher.menu.MenuRoute
import kotlinx.serialization.Serializable

@Serializable
data object MenuRouteData

fun NavController.navigateToMenu(navOptions: NavOptions? = null) {
    navigate(route = MenuRouteData, navOptions = navOptions)
}

fun NavGraphBuilder.menuScreen(
    onNavigateToGame: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    composable<MenuRouteData> {
        MenuRoute(
            onNavigateToGame = onNavigateToGame,
            onNavigateToLeaderboard = onNavigateToLeaderboard,
            onNavigateToSettings = onNavigateToSettings,
            modifier = Modifier.fillMaxSize()
        )
    }
}
