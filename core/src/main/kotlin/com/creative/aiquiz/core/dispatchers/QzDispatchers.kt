package com.creative.aiquiz.core.dispatchers

import kotlinx.coroutines.CoroutineDispatcher

interface QzDispatchers {
    val io: CoroutineDispatcher
    val main: CoroutineDispatcher
    val mainImmediate: CoroutineDispatcher
}
