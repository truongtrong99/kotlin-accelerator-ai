package com.creative.kta.ui.launcher.popup

import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveOpacity
import com.creative.kta.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

val defaultHazeStyle = HazeStyle(
    blurRadius = QzdsPrimitiveSpacing.Md,
    noiseFactor = 0F,
    tints = listOf(HazeTint(color = QzdsPrimitiveColors.Black.copy(alpha = QzdsPrimitiveOpacity.Subtle)))
)
