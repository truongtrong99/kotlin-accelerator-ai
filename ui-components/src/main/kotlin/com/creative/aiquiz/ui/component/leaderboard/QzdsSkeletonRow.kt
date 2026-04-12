package com.creative.aiquiz.ui.component.leaderboard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing

@Composable
fun QzdsSkeletonRow(modifier: Modifier = Modifier) {
    val shimmerColors = listOf(
        QzdsPrimitiveColors.White.copy(alpha = 0.1f),
        QzdsPrimitiveColors.White.copy(alpha = 0.25f),
        QzdsPrimitiveColors.White.copy(alpha = 0.1f),
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = QzdsPrimitiveMotion.VERY_SLOW, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim.value - 200f, 0f),
        end = Offset(translateAnim.value, 0f)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(QzdsPrimitiveSpacing.HugePlus)
            .clip(QzdsPrimitiveShape.Lg)
            .background(QzdsPrimitiveColors.White.copy(alpha = 0.05f))
            .padding(QzdsPrimitiveSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(Modifier.size(QzdsPrimitiveIconSize.Xl).clip(CircleShape).background(brush))
        Spacer(Modifier.width(QzdsPrimitiveSpacing.Xs))
        Box(Modifier.size(QzdsPrimitiveIconSize.Xxl).clip(CircleShape).background(brush))
        Spacer(Modifier.width(QzdsPrimitiveSpacing.Xs))
        Column(verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xxs)) {
            Box(Modifier.width(QzdsPrimitiveSpacing.Massive).height(14.dp).clip(QzdsPrimitiveShape.Sm).background(brush))
            Box(Modifier.width(QzdsPrimitiveSpacing.Giant).height(QzdsPrimitiveSpacing.Md2).clip(QzdsPrimitiveShape.Sm).background(brush))
        }
    }
}

@Preview
@Composable
private fun QzdsSkeletonRowPreview() {
    QzdsSkeletonRow(Modifier.fillMaxWidth().padding(QzdsPrimitiveSpacing.Sm))
}
