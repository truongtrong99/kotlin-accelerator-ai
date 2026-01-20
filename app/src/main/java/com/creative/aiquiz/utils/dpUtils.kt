package com.creative.aiquiz.utils

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
 
fun Float.pxToDp(density: Float): Dp {
    return (this / density).dp
}