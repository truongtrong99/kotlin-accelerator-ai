package com.creative.aiquiz.biz.dispatchers

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler

/**
 * Created by dan on 14/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class TestDispatchers(
    testScheduler: TestCoroutineScheduler
) : QzDispatchers {
    override val io: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
    override val main: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
}
