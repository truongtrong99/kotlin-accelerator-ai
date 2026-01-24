package com.creative.aiquiz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistry
import com.creative.aiquiz.core.navigation.GameRouteData
import com.creative.aiquiz.core.navigation.LeaderboardRouteData
import com.creative.aiquiz.core.navigation.MenuRouteData
import com.creative.aiquiz.core.navigation.SettingsRouteData
import timber.log.Timber

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // Discover navigation providers from dynamic feature modules
    val navigationRegistrars = remember { FeatureNavigationRegistry.discoverFeatureNavigationProviders() }

    // Create callbacks that features can use for navigation
    val navigationCallbacks = remember(navController) {
        object : FeatureNavigationCallbacks {
            override fun navigateToMenu() {
                navController.navigate(MenuRouteData)
            }

            override fun navigateToGame() {
                navController.navigate(GameRouteData)
            }

            override fun navigateToLeaderboard() {
                navController.navigate(LeaderboardRouteData)
            }

            override fun navigateToSettings() {
                navController.navigate(SettingsRouteData)
            }

            override fun navigateBack() {
                navController.navigateUp()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = SplashRouteData,
        modifier = modifier,
    ) {
        splashScreen(
            onNavigateToMenu = {
                navController.navigate(MenuRouteData) {
                    popUpTo<SplashRouteData> { inclusive = true }
                }
            }
        )

        navigationRegistrars.forEach { registrar ->
            with(registrar) {
                Timber.d("Registering navigation from: ${registrar::class.java.name}")
                registerComposable(navigationCallbacks)
            }
        }
    }
}
