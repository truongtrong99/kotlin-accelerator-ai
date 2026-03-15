package com.creative.aiquiz.ui.component.effect

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

fun Modifier.qzdsSpotlight(
    radius: Dp,
    enabled: Boolean,
): Modifier = composed {
    val animatedRadius by animateDpAsState(
        targetValue = if (enabled) radius else 0.dp,
        animationSpec = tween(
            durationMillis = QzdsPrimitiveMotion.Medium,
            easing = QzdsPrimitiveMotion.EaseStandard,
        ),
        label = "spotlightRadius",
    )

    drawWithContent {
        drawContent()

        if (animatedRadius > 0.dp) {
            val radiusPx = animatedRadius.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            val dimBrush = Brush.radialGradient(
                colors = listOf(QzdsPrimitiveColors.Transparent, QzdsPrimitiveColors.Black.copy(alpha = 0.75f)),
                center = center,
                radius = radiusPx,
            )

            drawRect(
                brush = dimBrush,
                blendMode = BlendMode.SrcOver,
            )
        } else if (!enabled) {
            drawRect(color = QzdsPrimitiveColors.Black.copy(alpha = 0.75f))
        }
    }
}
