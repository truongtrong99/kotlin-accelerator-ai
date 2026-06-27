package com.creative.kta.feature.game.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.creative.kta.theme.QzdsPrimitiveMotion
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.ui.component.game.answer.AnswerOption
import com.creative.kta.ui.component.game.answer.AnswerOptionUiState
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay

@Composable
internal fun GameScreenAnswerOptions(
    answerOptions: ImmutableList<AnswerOptionUiState>,
    currentQuestionIndex: Int,
    hazeState: HazeState,
    onAnswerClick: (String) -> Unit
) {
    answerOptions.forEachIndexed { index, answerOptionUiState ->
        key(answerOptionUiState.answerLabel) {
            GameScreenAnswerOptionItem(
                index = index,
                answerOptionUiState = answerOptionUiState,
                currentQuestionIndex = currentQuestionIndex,
                hazeState = hazeState,
                onAnswerClick = onAnswerClick
            )
        }
    }
}

@Composable
private fun GameScreenAnswerOptionItem(
    index: Int,
    answerOptionUiState: AnswerOptionUiState,
    currentQuestionIndex: Int,
    hazeState: HazeState,
    onAnswerClick: (String) -> Unit
) {
    val animationProgress = remember(currentQuestionIndex) {
        Animatable(0f)
    }
    LaunchedEffect(currentQuestionIndex) {
        animationProgress.snapTo(0f)
        delay(index * (QzdsPrimitiveMotion.SHORT / 2).toLong())
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    AnswerOption(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(vertical = QzdsPrimitiveSpacing.Xs)
            .graphicsLayer {
                val progress = animationProgress.value
                alpha = progress
                translationX = (1f - progress) * size.width * 0.08f
                translationY = (1f - progress) * size.height * 0.16f
                val scale = 0.98f + (0.02f * progress)
                scaleX = scale
                scaleY = scale
            },
        uiState = answerOptionUiState,
        hazeState = hazeState
    ) {
        onAnswerClick(answerOptionUiState.answerText)
    }
}
