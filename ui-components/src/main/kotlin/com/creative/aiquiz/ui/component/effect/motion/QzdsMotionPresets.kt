package com.creative.aiquiz.ui.component.effect.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.creative.aiquiz.theme.QzdsPrimitiveMotion

object QzdsMotionPresets {

    // Spring presets
    val Snappy: SpringSpec<Float> = spring(
        dampingRatio = 0.7f,
        stiffness = 800f,
    )

    val Bouncy: SpringSpec<Float> = spring(
        dampingRatio = 0.4f,
        stiffness = 500f,
    )

    val Gentle: SpringSpec<Float> = spring(
        dampingRatio = 0.8f,
        stiffness = 300f,
    )

    // Tween presets
    val Quick: TweenSpec<Float> = tween(
        durationMillis = QzdsPrimitiveMotion.SHORT,
        easing = QzdsPrimitiveMotion.EaseAccelerate,
    )

    val Smooth: TweenSpec<Float> = tween(
        durationMillis = QzdsPrimitiveMotion.MEDIUM,
        easing = QzdsPrimitiveMotion.EaseStandard,
    )

    val Dramatic: TweenSpec<Float> = tween(
        durationMillis = QzdsPrimitiveMotion.LONG,
        easing = QzdsPrimitiveMotion.EaseDecelerate,
    )

    // Game-specific
    val WrongAnswerShake: AnimationSpec<Float> = keyframes {
        durationMillis = QzdsPrimitiveMotion.EMPHASIS
        0f at 0
        -1f at QzdsPrimitiveMotion.EMPHASIS / 6
        1f at QzdsPrimitiveMotion.EMPHASIS / 3
        -1f at QzdsPrimitiveMotion.EMPHASIS / 2
        1f at QzdsPrimitiveMotion.EMPHASIS * 2 / 3
        -0.5f at QzdsPrimitiveMotion.EMPHASIS * 5 / 6
        0f at QzdsPrimitiveMotion.EMPHASIS
    }

    val CorrectAnswerPulse: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    val VictoryBounce: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow,
    )

    // Menu animation presets
    val ButtonPress: SpringSpec<Float> = spring(
        dampingRatio = 0.6f,
        stiffness = 1000f,
    )

    val EntryBounce: SpringSpec<Float> = spring(
        dampingRatio = 0.5f,
        stiffness = 600f,
    )

    val DialogSlide: SpringSpec<Float> = spring(
        dampingRatio = 0.7f,
        stiffness = 500f,
    )

    val RippleExpansion: TweenSpec<Float> = tween(
        durationMillis = QzdsPrimitiveMotion.VERY_SLOW,
        easing = QzdsPrimitiveMotion.EaseDecelerate,
    )
}
