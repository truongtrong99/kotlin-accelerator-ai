package com.creative.aiquiz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistry
import com.creative.aiquiz.core.navigation.GameRouteData
import com.creative.aiquiz.core.navigation.MenuRouteData
import com.creative.aiquiz.core.navigation.PaywallRouteData
import timber.log.Timber

@Suppress("ParamsComparedByRef")
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController= rememberNavController(),
) {
    // Discover navigation providers from dynamic feature modules
    val navigationRegistrars = remember { FeatureNavigationRegistry.discoverFeatureNavigationProviders() }

    val navigationCallbacks = remember(navController) {
        object : FeatureNavigationCallbacks {
            override fun navigateToMenu() {
                navController.navigate(MenuRouteData)
            }

            override fun navigateToGame(category: String?, isPractice: Boolean) {
                navController.navigate(GameRouteData(category = category, isPractice = isPractice))
            }

            override fun navigateToDailyGame() {
                navController.navigate(GameRouteData(isDailyChallenge = true))
            }

            override fun navigateToPaywall() {
                navController.navigate(PaywallRouteData)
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
        enterTransition = { NavTransitions.enterTransition },
        exitTransition = { NavTransitions.exitTransition },
        popEnterTransition = { NavTransitions.popEnterTransition },
        popExitTransition = { NavTransitions.popExitTransition },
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
                registerComposable(navigationCallbacks)
            }
        }
    }
}
