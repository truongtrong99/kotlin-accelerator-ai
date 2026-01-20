package com.creative.aiquiz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = SplashRouteData,
        modifier = modifier,
    ) {
        splashScreen(
            onNavigateToMenu = {
                navController.navigateToMenu(
                    navOptions {
                        popUpTo<SplashRouteData> { inclusive = true }
                    }
                )
            }
        )

        menuScreen(
            onNavigateToGame = { navController.navigateToGame() },
            onNavigateToLeaderboard = { navController.navigateToLeaderboard() },
            onNavigateToSettings = { navController.navigateToSettings() },
        )

        gameScreen(
            onNavigateBack = { navController.navigateUp() }
        )

        leaderboardScreen(
            onNavigateBack = { navController.navigateUp() }
        )

        settingsScreen(
            onNavigateBack = { navController.navigateUp() }
        )
    }
}

