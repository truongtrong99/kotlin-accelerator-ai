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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.theme.IconSizeXL
import com.creative.aiquiz.theme.IconSizeXXL
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXS
import com.creative.aiquiz.theme.White

@Composable
fun QzdsSkeletonRow(modifier: Modifier = Modifier) {
    val shimmerColors = listOf(
        White.copy(alpha = 0.1f),
        White.copy(alpha = 0.25f),
        White.copy(alpha = 0.1f),
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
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
            .height(72.dp)
            .clip(RoundedCornerShape(RadiusLarge))
            .background(White.copy(alpha = 0.05f))
            .padding(SpaceSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(Modifier.size(IconSizeXL).clip(CircleShape).background(brush))
        Spacer(Modifier.width(SpaceXS))
        Box(Modifier.size(IconSizeXXL).clip(CircleShape).background(brush))
        Spacer(Modifier.width(SpaceXS))
        Column(verticalArrangement = Arrangement.spacedBy(SpaceXXS)) {
            Box(Modifier.width(120.dp).height(14.dp).clip(RoundedCornerShape(4.dp)).background(brush))
            Box(Modifier.width(80.dp).height(12.dp).clip(RoundedCornerShape(4.dp)).background(brush))
        }
    }
}

@Preview
@Composable
private fun QzdsSkeletonRowPreview() {
    QzdsSkeletonRow(Modifier.fillMaxWidth().padding(SpaceSmall))
}
