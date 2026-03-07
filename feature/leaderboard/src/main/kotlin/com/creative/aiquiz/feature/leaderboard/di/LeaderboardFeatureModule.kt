package com.creative.aiquiz.feature.leaderboard.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val leaderboardFeatureModule = module {
    viewModelOf(::LeaderboardViewModel)
}

class LeaderboardFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(leaderboardFeatureModule)
}
