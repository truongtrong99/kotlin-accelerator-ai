package com.creative.aiquiz.feature.game.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.navigation.GameRouteData
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistrar
import com.creative.aiquiz.feature.game.screen.GameRoute
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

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
            ) { backStackEntry ->
                val routeData = backStackEntry.toRoute<GameRouteData>()
                GameRoute(
                    modifier = Modifier.fillMaxSize(),
                    onNavigateBack = callbacks::navigateBack,
                    onNavigateToPaywall = callbacks::navigateToPaywall,
                    isPractice = routeData.isPractice,
                    isDailyChallenge = routeData.isDailyChallenge,
                )
            }
        }
    }
}
