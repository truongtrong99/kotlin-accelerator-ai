package com.creative.aiquiz.feature.game.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.navigation.GameRouteData
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistrar
import com.creative.aiquiz.feature.game.screen.GameRoute

class GameNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar = object : FeatureNavigationRegistrar {
        override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
            composable<GameRouteData> {
                GameRoute(
                    modifier = Modifier.fillMaxSize(),
                    onNavigateBack = callbacks::navigateBack,
                )
            }
        }
    }
}
