package com.creative.aiquiz.ui.launcher.popup

import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.theme.RadiusLarge
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

val defaultHazeStyle = HazeStyle(
    blurRadius = RadiusLarge,
    noiseFactor = 0F,
    tints = listOf(HazeTint(color = Color.Black.copy(alpha = 0.1f)))
)
