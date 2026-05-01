package com.creative.kta.core.di

import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.core.dispatchers.QzDispatchersImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val coreModule = module {
    single<QzDispatchers> { QzDispatchersImpl() }
    single<CoroutineScope>(ScopeQualifier.SINGLETON) { CoroutineScope(SupervisorJob() + get<QzDispatchers>().main) }
    factory<CoroutineScope>(ScopeQualifier.FACTORY) { CoroutineScope(SupervisorJob() + get<QzDispatchers>().main) }
}
