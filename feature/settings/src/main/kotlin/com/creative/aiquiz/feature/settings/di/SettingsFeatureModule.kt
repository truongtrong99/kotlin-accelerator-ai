package com.creative.aiquiz.feature.settings.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.settings.viewmodel.SettingViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val settingsFeatureModule = module {
    viewModelOf(::SettingViewModel)
}

class SettingsFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(settingsFeatureModule)
}

