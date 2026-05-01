package com.creative.kta.feature.paywall.navigation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.dialog
import com.creative.kta.core.navigation.FeatureNavigationCallbacks
import com.creative.kta.core.navigation.FeatureNavigationProvider
import com.creative.kta.core.navigation.FeatureNavigationRegistrar
import com.creative.kta.core.navigation.PaywallRouteData
import com.creative.kta.feature.paywall.screen.PaywallRoute

class PaywallNavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar = object : FeatureNavigationRegistrar {
        override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
            dialog<PaywallRouteData>(
                dialogProperties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                PaywallRoute(
                    onNavigateBack = callbacks::navigateBack,
                    modifier = Modifier.fillMaxWidth().wrapContentHeight()
                )
            }
        }
    }
}
