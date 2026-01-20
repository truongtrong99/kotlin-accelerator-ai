package com.creative.aiquiz.biz.dispatchers

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Created by dan on 13/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface QzDispatchers {
    val io: CoroutineDispatcher
    val main: CoroutineDispatcher
}