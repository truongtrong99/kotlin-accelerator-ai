package com.creative.aiquiz.feature.game.popup.ai_assistant

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.feature.game.dialog.content.AIAssistantContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
internal fun AIAssistantDialog(
    content: AIAssistantContent?,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    DialogScaffold(content = content, hazeState = hazeState) { safeContent ->
        AIAssistantPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md),
            content = safeContent,
            onUnderstandClick = onDismiss
        )
    }
}

@Composable
internal fun AIAssistantPopupContent(
    modifier: Modifier,
    content: AIAssistantContent,
    onUnderstandClick: () -> Unit = {}
) {
    Box(modifier.padding(QzdsPrimitiveSpacing.Sm)) {
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)),
                    shape = QzdsPrimitiveShape.Lg
                )
                .border(
                    QzdsPrimitiveSpacing.Xxxs, brush = Brush.verticalGradient(colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.1F))),
                    QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
                    .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveShape.Lg)
            ) {
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(QzdsPrimitiveSpacing.Xxl)
                        .background(QzdsPrimitiveColors.Blue500, shape = QzdsTheme.bottomSheet.containerShape)
                        .innerShadow(
                            shape = QzdsTheme.bottomSheet.containerShape,
                            shadow = Shadow(
                                radius = QzdsPrimitiveSpacing.Sm2,
                                color = QzdsPrimitiveColors.White.copy(alpha = 0.64F),
                            )
                        )
                        .background(
                            brush = object : ShaderBrush() {
                                override fun createShader(size: Size): Shader {
                                    val biggerDimension = maxOf(size.height, size.width)
                                    return RadialGradientShader(
                                        colors = listOf(QzdsPrimitiveColors.Mint500.copy(alpha = 0.86F), QzdsPrimitiveColors.Transparent),
                                        center = size.center,
                                        radius = biggerDimension / 2.5f,
                                        colorStops = listOf(0f, 0.95f)
                                    )
                                }
                            },
                        ), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.ai_assistant).uppercase(),
                        Modifier,
                        color = QzdsPrimitiveColors.White,
                        style = QzdsTheme.typography.subtitle2.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = QzdsPrimitiveColors.White,
                                blurRadius = 4f
                            )
                        )
                    )
                    Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
                    AsyncImage(
                        model = R.drawable.spark_colorful, null, Modifier.size(
                            QzdsPrimitiveIconSize.SmPlus
                        )
                    )
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = QzdsPrimitiveSpacing.Xxl)
                        .padding(top = QzdsPrimitiveSpacing.Md)
                        .padding(horizontal = QzdsPrimitiveSpacing.Md)
                ) {
                    AnimatedContent(
                        targetState = content.isLoading,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "ai_assistant_loading"
                    ) { isLoading ->
                        if (isLoading) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = QzdsPrimitiveSpacing.Lg),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(QzdsPrimitiveSpacing.Xxl),
                                    color = QzdsPrimitiveColors.Purple500
                                )
                                Spacer(Modifier.height(QzdsPrimitiveSpacing.Md))
                                Text(
                                    stringResource(R.string.ai_is_thinking),
                                    color = QzdsPrimitiveColors.Black.copy(alpha = 0.6F),
                                    style = QzdsTheme.typography.caption1
                                )
                            }
                        } else {
                            Column(Modifier.fillMaxWidth()) {
                                Text(
                                    content.selectedAnswer,
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = QzdsPrimitiveColors.Green200.copy(alpha = 0.3F),
                                            shape = QzdsPrimitiveShape.Full
                                        )
                                        .padding(vertical = QzdsPrimitiveSpacing.Sm, horizontal = QzdsPrimitiveSpacing.Lg),
                                    color = QzdsPrimitiveColors.Green400,
                                    style = QzdsTheme.typography.body2Bold,
                                    textAlign = TextAlign.Center
                                )

                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = QzdsPrimitiveSpacing.Sm),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .weight(0.3F)
                                            .height(QzdsPrimitiveSpacing.Xxs)
                                            .background(color = QzdsPrimitiveColors.Black.copy(alpha = 0.35F), shape = QzdsPrimitiveShape.Full)
                                    )
                                    Text(
                                        "${content.confidencePercentage}%",
                                        Modifier.weight(0.3F),
                                        color = QzdsPrimitiveColors.Blue400,
                                        style = QzdsTheme.typography.h3,
                                        textAlign = TextAlign.Center,
                                    )
                                    Box(
                                        Modifier
                                            .weight(0.3F)
                                            .height(QzdsPrimitiveSpacing.Xxs)
                                            .background(color = QzdsPrimitiveColors.Black.copy(alpha = 0.35F), shape = QzdsPrimitiveShape.Full)
                                    )
                                }
                                Text(
                                    content.explanation,
                                    Modifier.padding(vertical = QzdsPrimitiveSpacing.Xs),
                                    color = QzdsPrimitiveColors.Black,
                                    style = QzdsTheme.typography.caption1
                                )
                            }
                        }
                    }
                    QzdsGameButton(
                        Modifier
                            .padding(QzdsPrimitiveSpacing.Md)
                            .fillMaxWidth()
                            .height(QzdsPrimitiveIconSize.Xxl), QzdsGameButtonUiState(
                            text = stringResource(R.string.understand).uppercase(),
                            iconUrl = null,
                            iconRes = null,
                            color = if (content.isLoading) QzdsPrimitiveColors.Grey500 else QzdsPrimitiveColors.Purple500,
                            isEnable = !content.isLoading
                        )
                    ) { onUnderstandClick() }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AIAssistantDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier
            .fillMaxSize()
            .hazeSource(haze)
        )
        AIAssistantDialog(
            content = AIAssistantContent(
                selectedAnswer = "C - Alexander Graham Bell",
                confidencePercentage = 95,
                explanation = "The telephone was invented by Alexander Graham Bell in 1876. He was a Scottish-born inventor, scientist, and engineer who is credited with inventing the first practical telephone. Bell's invention revolutionized communication and laid the foundation for modern telecommunications.",
            ),
            hazeState = haze,
            onDismiss = {}
        )
    }
}
