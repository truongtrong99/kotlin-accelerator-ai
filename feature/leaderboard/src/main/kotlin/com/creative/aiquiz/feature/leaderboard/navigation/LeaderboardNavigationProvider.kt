package com.creative.aiquiz.feature.leaderboard.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.navigation.LeaderboardRouteData
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistrar
import com.creative.aiquiz.feature.leaderboard.screen.LeaderBoardScreen

class LeaderboardNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar = object : FeatureNavigationRegistrar {
        override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
            composable<LeaderboardRouteData> {
                LeaderBoardScreen(
                    onNavigateBack = callbacks::navigateBack,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
