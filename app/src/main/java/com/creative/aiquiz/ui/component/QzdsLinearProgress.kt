package com.creative.aiquiz.ui.component

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.biz.level.LevelConfig
import com.creative.aiquiz.ui.theme.Blue500
import com.creative.aiquiz.ui.theme.MilestoneGold
import com.creative.aiquiz.ui.theme.MilestoneGoldLight
import com.creative.aiquiz.ui.theme.MilestoneOrange
import com.creative.aiquiz.ui.theme.MilestoneOrangeLight
import com.creative.aiquiz.ui.theme.Mint500
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.White500
import com.creative.aiquiz.utils.pxToDp

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 *
 * Progress bar with milestone-aware color states for XP visualization.
 */

/**
 * Progress bar color states for milestone feedback.
 */
enum class ProgressBarState {
    NORMAL,      // Blue gradient - standard progress
    APPROACHING, // Orange gradient - within 80% of milestone
    MILESTONE    // Gold pulse - at milestone level
}

/**
 * Determines progress bar state based on level and progress.
 *
 * @param currentLevel Player's current level
 * @param progressPercent Progress toward next level (0-1)
 * @return ProgressBarState for UI styling
 */
fun getProgressBarState(currentLevel: Long, progressPercent: Float): ProgressBarState {
    val nextLevel = currentLevel + 1
    val isMilestoneNext = LevelConfig.isMilestoneLevel(nextLevel)

    return when {
        LevelConfig.isMilestoneLevel(currentLevel) -> ProgressBarState.MILESTONE
        isMilestoneNext && progressPercent >= 0.8f -> ProgressBarState.APPROACHING
        else -> ProgressBarState.NORMAL
    }
}

@Composable
fun QzdsLinearProgress(
    modifier: Modifier = Modifier,
    progress: Float,
    progressBarState: ProgressBarState = ProgressBarState.NORMAL,
    animationSpec: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
) {
    var maxProgressWidth by remember { mutableFloatStateOf(0F) }
    val density = LocalDensity.current

    // Animate progress changes smoothly
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = animationSpec,
        label = "progress_animation"
    )

    // Pulsing alpha animation for milestone state
    val pulseAlpha by animateFloatAsState(
        targetValue = if (progressBarState == ProgressBarState.MILESTONE) 0.7f else 1f,
        animationSpec = if (progressBarState == ProgressBarState.MILESTONE) {
            infiniteRepeatable(
                animation = tween(500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            snap()
        },
        label = "pulse_animation"
    )

    // State-based gradient brush
    val gradientBrush = remember(progressBarState) {
        when (progressBarState) {
            ProgressBarState.NORMAL -> Brush.horizontalGradient(listOf(Blue500, Mint500))
            ProgressBarState.APPROACHING -> Brush.horizontalGradient(listOf(MilestoneOrange, MilestoneOrangeLight))
            ProgressBarState.MILESTONE -> Brush.horizontalGradient(listOf(MilestoneGold, MilestoneGoldLight))
        }
    }

    Box(
        modifier
            .background(color = White500.copy(alpha = 0.1f), shape = RoundedCornerShape(100F))
            .border(BorderStroke(SpaceXXXS, White.copy(alpha = 0.1f)), RoundedCornerShape(RadiusFull))
            .onGloballyPositioned { maxProgressWidth = it.size.width.toFloat() }
            .clip(RoundedCornerShape(RadiusFull))
    ) {
        Box(
            modifier = Modifier
                .width((maxProgressWidth * animatedProgress).pxToDp(density.density))
                .fillMaxHeight()
                .alpha(pulseAlpha)
                .background(brush = gradientBrush, shape = RoundedCornerShape(RadiusFull))
                .border(BorderStroke(SpaceXXXS, White.copy(alpha = 0.1f)), RoundedCornerShape(RadiusFull))
        )
    }
}

// region Previews

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun QzdsLinearProgressEmptyPreview() {
    Box(modifier = Modifier.padding(12.dp)) {
        QzdsLinearProgress(Modifier.fillMaxWidth().height(24.dp), progress = 0f)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun QzdsLinearProgressQuarterPreview() {
    Box(modifier = Modifier.padding(12.dp)) {
        QzdsLinearProgress(Modifier.fillMaxWidth().height(24.dp), progress = 0.25f)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun QzdsLinearProgressHalfPreview() {
    Box(modifier = Modifier.padding(12.dp)) {
        QzdsLinearProgress(Modifier.fillMaxWidth().height(24.dp), progress = 0.5f)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E)
@Composable
private fun QzdsLinearProgressFullPreview() {
    Box(modifier = Modifier.padding(12.dp)) {
        QzdsLinearProgress(Modifier.fillMaxWidth().height(24.dp), progress = 1f)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E, name = "Large Size")
@Composable
private fun QzdsLinearProgressLargePreview() {
    Box(modifier = Modifier.padding(12.dp)) {
        QzdsLinearProgress(Modifier.fillMaxWidth().height(48.dp), progress = 0.7f)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E, name = "Approaching Milestone")
@Composable
private fun QzdsLinearProgressApproachingPreview() {
    Box(modifier = Modifier.padding(12.dp)) {
        QzdsLinearProgress(
            Modifier.fillMaxWidth().height(24.dp),
            progress = 0.85f,
            progressBarState = ProgressBarState.APPROACHING
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A2E, name = "At Milestone")
@Composable
private fun QzdsLinearProgressMilestonePreview() {
    Box(modifier = Modifier.padding(12.dp)) {
        QzdsLinearProgress(
            Modifier.fillMaxWidth().height(24.dp),
            progress = 0.5f,
            progressBarState = ProgressBarState.MILESTONE
        )
    }
}

// endregion
