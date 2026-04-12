package com.creative.aiquiz.feature.paywall.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.paywall.viewmodel.PaywallViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val paywallFeatureModule = module {
    viewModelOf(::PaywallViewModel)
}

class PaywallFeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf(paywallFeatureModule)
}
