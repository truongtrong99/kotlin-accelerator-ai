package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

fun Modifier.qzdsShimmer(enabled: Boolean): Modifier = composed {
    if (!enabled) return@composed this

    val transition = rememberInfiniteTransition(label = "qzdsShimmer")

    val progress by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = QzdsPrimitiveMotion.VERY_SLOW,
                easing = QzdsPrimitiveMotion.EaseStandard,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )

    drawWithContent {
        drawContent()

        val shimmerWidth = size.width * 0.4f
        val offsetX = size.width * progress

        val brush = Brush.linearGradient(
            colors = listOf(
                QzdsPrimitiveColors.Transparent,
                QzdsPrimitiveColors.White.copy(alpha = 0.4f),
                QzdsPrimitiveColors.White.copy(alpha = 0.7f),
                QzdsPrimitiveColors.White.copy(alpha = 0.4f),
                QzdsPrimitiveColors.Transparent,
            ),
            start = Offset(offsetX - shimmerWidth, 0f),
            end = Offset(offsetX + shimmerWidth, size.height),
        )

        drawRect(
            brush = brush,
            blendMode = BlendMode.SrcIn,
        )
    }
}
