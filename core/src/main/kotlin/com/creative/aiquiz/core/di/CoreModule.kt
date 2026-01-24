package com.creative.aiquiz.core.di

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.core.dispatchers.QzDispatchersImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val coreModule = module {
    factory<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Main) }
    single<QzDispatchers> { QzDispatchersImpl() }
}
