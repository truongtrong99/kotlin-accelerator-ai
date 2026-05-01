package com.creative.kta.feature.menu.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.kta.core.navigation.FeatureNavigationCallbacks
import com.creative.kta.core.navigation.FeatureNavigationProvider
import com.creative.kta.core.navigation.FeatureNavigationRegistrar
import com.creative.kta.core.navigation.MenuRouteData
import com.creative.kta.feature.menu.screen.MenuRoute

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
