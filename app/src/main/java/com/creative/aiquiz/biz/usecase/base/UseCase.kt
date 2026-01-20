package com.creative.aiquiz.biz.usecase.base

/**
 * Base class for suspend use-cases with typed input and output.
 *
 * Implements the generic UseCase pattern for Clean Architecture.
 * Use `Unit` as Input type for use-cases that don't require parameters.
 *
 * @param Input The input parameter type (use Unit for no input)
 * @param Output The return type
 */
abstract class UseCase<in Input, out Output> {
    /**
     * Execute the use case.
     * @param input The input parameter
     * @return The result of type Output
     */
    abstract suspend operator fun invoke(input: Input): Output
}
