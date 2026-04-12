package com.creative.aiquiz.feature.menu.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistrar
import com.creative.aiquiz.core.navigation.MenuRouteData
import com.creative.aiquiz.feature.menu.screen.MenuRoute

@Suppress("unused")
class MenuNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar = object : FeatureNavigationRegistrar {
        override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
            composable<MenuRouteData> {
                MenuRoute(
                    onNavigateToGame = callbacks::navigateToGame,
                    onNavigateToDailyGame = callbacks::navigateToDailyGame,
                    onNavigateToPaywall = callbacks::navigateToPaywall
                )
            }
        }
    }
}
