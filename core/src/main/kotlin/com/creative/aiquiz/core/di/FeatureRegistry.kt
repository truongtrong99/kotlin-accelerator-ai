package com.creative.aiquiz.core.di

import org.koin.core.module.Module
import timber.log.Timber

object FeatureRegistry {

    private val KNOWN_FEATURE_INITIALIZERS = listOf(
        "com.creative.aiquiz.feature.game.di.GameFeatureInitializer",
        "com.creative.aiquiz.feature.menu.di.MenuFeatureInitializer",
        "com.creative.aiquiz.feature.leaderboard.di.LeaderboardFeatureInitializer",
        "com.creative.aiquiz.feature.settings.di.SettingsFeatureInitializer",
    )

    fun discoverFeatureModules(): List<Module> {
        return discoverViaManualLoading()
    }

    private fun discoverViaManualLoading(): List<Module> {
        Timber.d("Loading feature modules manually...")

        val modules = mutableListOf<Module>()

        KNOWN_FEATURE_INITIALIZERS.forEach { className ->
            try {
                val clazz = Class.forName(className)
                val initializer = clazz.getDeclaredConstructor().newInstance() as FeatureModuleInitializer
                Timber.d("Loaded feature module: ${initializer::class.java.simpleName}")
                modules.addAll(initializer.koinModules)
            } catch (e: ClassNotFoundException) {
                Timber.e(e, "Feature module not found (may not be installed): $className")
            } catch (e: Exception) {
                Timber.e(e, "Failed to load feature module: $className")
            }
        }

        Timber.d("Manual loading: Total feature modules loaded: ${modules.size}")
        return modules
    }
}
