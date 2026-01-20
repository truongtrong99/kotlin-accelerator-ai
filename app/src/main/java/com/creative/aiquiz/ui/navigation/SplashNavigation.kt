package com.creative.aiquiz.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.ui.launcher.splash.SplashRoute
import kotlinx.serialization.Serializable

@Serializable
data object SplashRouteData

fun NavGraphBuilder.splashScreen(
    onNavigateToMenu: () -> Unit,
) {
    composable<SplashRouteData> {
        SplashRoute(
            onNavigateToMenu = onNavigateToMenu,
            modifier = Modifier.fillMaxSize()
        )
    }
}
