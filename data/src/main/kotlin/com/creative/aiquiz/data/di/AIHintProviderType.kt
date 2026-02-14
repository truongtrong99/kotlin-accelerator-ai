package com.creative.aiquiz.data.di

import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.QualifierValue

enum class AIHintProviderType : Qualifier {
    GEMINI,
    LOCAL;

    override val value: QualifierValue get() = name
}
