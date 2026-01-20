package com.creative.aiquiz.biz.usecase.base

import kotlinx.coroutines.flow.Flow

/**
 * Base class for Flow-returning use-cases with typed input and output.
 *
 * Implements the generic UseCase pattern for Clean Architecture.
 * Use `Unit` as Input type for use-cases that don't require parameters.
 *
 * @param Input The input parameter type (use Unit for no input)
 * @param Output The Flow element type
 */
abstract class FlowUseCase<in Input, out Output> {
    /**
     * Execute the use case.
     * @param input The input parameter
     * @return Flow of type Output
     */
    abstract operator fun invoke(input: Input): Flow<Output>
}
