package com.creative.kta.feature.game.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.kta.core.navigation.FeatureNavigationCallbacks
import com.creative.kta.core.navigation.FeatureNavigationProvider
import com.creative.kta.core.navigation.GameRouteData
import com.creative.kta.core.navigation.FeatureNavigationRegistrar
import com.creative.kta.feature.game.screen.GameRoute
import com.creative.kta.theme.QzdsPrimitiveMotion

class GameNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar = object : FeatureNavigationRegistrar {
        override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
            composable<GameRouteData>(
                enterTransition = {
                    fadeIn(tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseDecelerate))
                },
                popExitTransition = {
                    fadeOut(tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseStandard))
                }
            ) { _ ->
                GameRoute(
                    modifier = Modifier.fillMaxSize(),
                    onNavigateBack = callbacks::navigateBack,
                    onNavigateToPaywall = callbacks::navigateToPaywall,
                )
            }
        }
    }
}
