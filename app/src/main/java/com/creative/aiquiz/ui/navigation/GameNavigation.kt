package com.creative.aiquiz.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.creative.aiquiz.ui.launcher.game.GameRoute
import kotlinx.serialization.Serializable

@Serializable
data object GameRouteData

fun NavController.navigateToGame(navOptions: NavOptions? = null) {
    navigate(route = GameRouteData, navOptions = navOptions)
}

fun NavGraphBuilder.gameScreen(
    onNavigateBack: () -> Unit,
) {
    composable<GameRouteData> {
        GameRoute(
            modifier = Modifier.fillMaxSize(),
            onNavigateBack = onNavigateBack,
        )
    }
}
