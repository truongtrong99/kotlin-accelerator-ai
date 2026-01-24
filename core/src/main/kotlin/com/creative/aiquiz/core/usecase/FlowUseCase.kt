package com.creative.aiquiz.core.usecase

import kotlinx.coroutines.flow.Flow

abstract class FlowUseCase<in Input, out Output> {

    abstract operator fun invoke(input: Input): Flow<Output>
}
