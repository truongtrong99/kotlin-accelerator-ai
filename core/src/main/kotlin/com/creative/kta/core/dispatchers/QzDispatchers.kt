package com.creative.kta.core.dispatchers

import kotlinx.coroutines.CoroutineDispatcher

interface QzDispatchers {
    val io: CoroutineDispatcher
    val main: CoroutineDispatcher
    val mainImmediate: CoroutineDispatcher
}
