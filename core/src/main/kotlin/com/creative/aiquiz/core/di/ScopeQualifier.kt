package com.creative.aiquiz.core.di

import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.QualifierValue

/** Distinguishes singleton vs factory CoroutineScope in Koin DI. */
enum class ScopeQualifier : Qualifier {
    /** App-wide singleton scope — survives activity recreation, use for fire-and-forget work. */
    SINGLETON,

    /** Fresh scope per injection — caller owns cancellation. */
    FACTORY;

    override val value: QualifierValue get() = name
}
