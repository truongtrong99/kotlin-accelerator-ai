package com.creative.aiquiz.ui.launcher.popup

import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.ui.theme.RadiusLarge
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

/**
 * Created by dan on 9/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

val defaultHazeStyle = HazeStyle(
    blurRadius = RadiusLarge,
    noiseFactor = 0F,
    tints = listOf(HazeTint(color = Color.Black.copy(alpha = 0.1f)))
)