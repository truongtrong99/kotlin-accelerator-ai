package com.creative.aiquiz.feature.leaderboard.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import org.koin.core.module.Module
import org.koin.dsl.module

internal val leaderboardFeatureModule = module {
    // Add leaderboard ViewModels and dependencies here

}

class LeaderboardFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(leaderboardFeatureModule)
}
