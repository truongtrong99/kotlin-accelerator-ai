package com.creative.kta.ui.launcher.popup

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveOpacity
import com.creative.kta.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

val defaultHazeStyle = HazeStyle(
    blurRadius = QzdsPrimitiveSpacing.Md,
    noiseFactor = 0F,
    tints = listOf(HazeTint(color = QzdsPrimitiveColors.Black.copy(alpha = QzdsPrimitiveOpacity.Subtle)))
)

val defaultHazeFallbackDimColor: Color = QzdsPrimitiveColors.Black900.copy(alpha = 0.99f)

fun shouldUseHaze(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = sdkInt >= Build.VERSION_CODES.TIRAMISU

fun Modifier.qzdsHazeSource(state: HazeState): Modifier =
    if (shouldUseHaze()) hazeSource(state) else this

fun Modifier.qzdsHazeEffectOrDim(
    state: HazeState,
    style: HazeStyle = defaultHazeStyle,
    dimColor: Color = defaultHazeFallbackDimColor
): Modifier =
    if (shouldUseHaze()) {
        hazeEffect(state, style = style)
    } else {
        background(color = dimColor)
    }
