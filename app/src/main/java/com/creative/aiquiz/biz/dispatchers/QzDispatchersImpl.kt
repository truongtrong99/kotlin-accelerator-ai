package com.creative.aiquiz.biz.dispatchers

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Created by dan on 13/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class QzDispatchersImpl : QzDispatchers {
    override val io: CoroutineDispatcher
        get() = kotlinx.coroutines.Dispatchers.IO
    override val main: CoroutineDispatcher
        get() = kotlinx.coroutines.Dispatchers.Main
}
