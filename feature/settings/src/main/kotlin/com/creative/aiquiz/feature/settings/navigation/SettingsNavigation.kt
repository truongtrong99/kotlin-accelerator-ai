package com.creative.aiquiz.feature.settings.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistrar
import com.creative.aiquiz.core.navigation.SettingsRouteData
import com.creative.aiquiz.feature.settings.screen.SettingRoute

class SettingsNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar = object : FeatureNavigationRegistrar {
        override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
            composable<SettingsRouteData> {
                SettingRoute(
                    onNavigateBack = callbacks::navigateBack,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
