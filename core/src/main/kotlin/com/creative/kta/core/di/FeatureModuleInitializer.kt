package com.creative.kta.core.di

import org.koin.core.module.Module

interface FeatureModuleInitializer {

    val koinModules: List<Module>
}
