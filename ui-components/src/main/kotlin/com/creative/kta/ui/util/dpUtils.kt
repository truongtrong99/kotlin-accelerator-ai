package com.creative.kta.ui.util

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Float.pxToDp(density: Float): Dp {
    return (this / density).dp
}
