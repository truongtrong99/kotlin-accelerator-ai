package com.creative.aiquiz.core.navigation

import androidx.navigation.NavGraphBuilder
import timber.log.Timber

interface FeatureNavigationRegistrar {
    fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks)
}

interface FeatureNavigationCallbacks {
    fun navigateToMenu()
    fun navigateToGame()
    fun navigateToLeaderboard()
    fun navigateToSettings()
    fun navigateBack()
}

interface FeatureNavigationProvider {

    val featureNavigationRegistrar: FeatureNavigationRegistrar
}

object FeatureNavigationRegistry {

    private val KNOWN_NAVIGATION_PROVIDERS = listOf(
        "com.creative.aiquiz.feature.game.navigation.GameNavigationProvider",
        "com.creative.aiquiz.feature.menu.navigation.MenuNavigationProvider",
        "com.creative.aiquiz.feature.leaderboard.navigation.LeaderboardNavigationProvider",
        "com.creative.aiquiz.feature.settings.navigation.SettingsNavigationProvider",
    )

    fun discoverFeatureNavigationProviders(): List<FeatureNavigationRegistrar> {
        return discoverViaManualLoading()
    }

    private fun discoverViaManualLoading(): List<FeatureNavigationRegistrar> {
        Timber.d("Loading navigation providers manually...")

        val registrars = mutableListOf<FeatureNavigationRegistrar>()

        KNOWN_NAVIGATION_PROVIDERS.forEach { className ->
            try {
                val clazz = Class.forName(className)
                val provider = clazz.getDeclaredConstructor().newInstance() as FeatureNavigationProvider
                Timber.d("Loaded navigation provider: ${provider::class.java.simpleName}")
                registrars.add(provider.featureNavigationRegistrar)
            } catch (e: ClassNotFoundException) {
                Timber.e(e, "Navigation provider not found (may not be installed): $className")
            } catch (e: Exception) {
                Timber.e(e, "Failed to load navigation provider: $className")
            }
        }

        Timber.d("Manual loading: Total navigation providers loaded: ${registrars.size}")
        return registrars
    }
}
