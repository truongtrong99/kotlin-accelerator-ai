package com.creative.aiquiz.core.dispatchers

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler

class TestDispatchers(
    testScheduler: TestCoroutineScheduler
) : QzDispatchers {
    override val io: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
    override val main: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
    override val mainImmediate: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
}
