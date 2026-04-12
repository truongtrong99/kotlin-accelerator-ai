package com.creative.aiquiz.feature.game.popup.ai_explan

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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.R as GameR
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.feature.game.dialog.content.AIExplanationContent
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
internal fun AIExplanationDialog(
    content: AIExplanationContent?,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    DialogScaffold(content = content, hazeState = hazeState) { safeContent ->
        AIExplanationPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md),
            content = safeContent,
            onButtonClick = onDismiss
        )
    }
}

@Composable
internal fun AIExplanationPopupContent(
    modifier: Modifier,
    content: AIExplanationContent,
    onButtonClick: () -> Unit = {}
) {
    val headerGlowBrush = remember {
        object : ShaderBrush() {
            override fun createShader(size: Size): Shader {
                val biggerDimension = maxOf(size.height, size.width)
                return RadialGradientShader(
                    colors = listOf(QzdsPrimitiveColors.Mint500.copy(alpha = 0.86F), QzdsPrimitiveColors.Transparent),
                    center = size.center,
                    radius = biggerDimension / 2.5f,
                    colorStops = listOf(0f, 0.95f)
                )
            }
        }
    }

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
                        .background(brush = headerGlowBrush),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.ai_explanations).uppercase(),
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
                        model = R.drawable.spark_colorful, "AI explanation icon", Modifier.size(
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
                    Text(
                        content.question,
                        Modifier
                            .fillMaxWidth(),
                        color = QzdsPrimitiveColors.Black,
                        style = QzdsTheme.typography.body1Bold,
                        textAlign = TextAlign.Start
                    )

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = QzdsPrimitiveSpacing.Sm),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_lightning, stringResource(GameR.string.correct_answer_icon),
                            colorFilter = ColorFilter.tint(color = QzdsPrimitiveColors.Green500),
                            modifier = Modifier.size(QzdsPrimitiveIconSize.Md)
                        )
                        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
                        Text(
                            content.correctAnswer,
                            Modifier.wrapContentWidth(),
                            color = QzdsPrimitiveColors.Black,
                            style = QzdsTheme.typography.body2,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Box(Modifier.height(1.dp).fillMaxWidth().background(
                        color = QzdsPrimitiveColors.Black.copy(alpha = 0.1F), shape = QzdsPrimitiveShape.Full
                    ))

                    Text(
                        content.explanation,
                        Modifier.padding(vertical = QzdsPrimitiveSpacing.Sm),
                        color = QzdsPrimitiveColors.Black,
                        style = QzdsTheme.typography.caption1
                    )
                    QzdsGameButton(
                        Modifier
                            .padding(QzdsPrimitiveSpacing.Md)
                            .fillMaxWidth()
                            .height(QzdsPrimitiveIconSize.Xxl),
                        QzdsGameButtonUiState(
                            text = stringResource(GameR.string.understand).uppercase(),
                            iconUrl = null,
                            iconRes = null,
                            color = content.buttonColor,
                            textGlow = true
                        )
                    ) { onButtonClick() }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AIExplanationDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(haze))
        AIExplanationDialog(
            content = AIExplanationContent.sample,
            hazeState = haze,
            onDismiss = {}
        )
    }
}
