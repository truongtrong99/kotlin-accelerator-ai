package com.creative.aiquiz.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.creative.aiquiz.ui.launcher.setting.SettingRoute
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRouteData

fun NavController.navigateToSettings(navOptions: NavOptions? = null) {
    navigate(route = SettingsRouteData, navOptions = navOptions)
}

fun NavGraphBuilder.settingsScreen(
    onNavigateBack: () -> Unit,
) {
    composable<SettingsRouteData> {
        SettingRoute(
            onNavigateBack = onNavigateBack,
            modifier = Modifier.fillMaxSize()
        )
    }
}
