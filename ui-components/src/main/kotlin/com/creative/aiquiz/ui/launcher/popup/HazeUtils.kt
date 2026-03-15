package com.creative.aiquiz.ui.launcher.popup

import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveOpacity
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

val defaultHazeStyle = HazeStyle(
    blurRadius = QzdsPrimitiveSpacing.Md,
    noiseFactor = 0F,
    tints = listOf(HazeTint(color = QzdsPrimitiveColors.Black.copy(alpha = QzdsPrimitiveOpacity.Subtle)))
)
