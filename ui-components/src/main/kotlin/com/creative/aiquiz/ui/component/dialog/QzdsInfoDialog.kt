package com.creative.aiquiz.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Immutable
data class QzdsInfoDialogContent(
    val title: String,
    val message: String,
    val buttonText: String = "OK",
    val buttonColor: Color = QzdsPrimitiveColors.Blue500,
    val iconRes: Int = R.drawable.ic_sparkle
) {
    companion object {
        val sample = QzdsInfoDialogContent(
            title = "Information",
            message = "This is a sample info message.",
            buttonText = "Got it"
        )
    }
}

@Composable
fun QzdsInfoDialog(
    content: QzdsInfoDialogContent?,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    DialogScaffold(
        content = content,
        hazeState = hazeState,
        onBackdropClick = onDismiss
    ) { safeContent ->
        QzdsInfoDialogBody(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { /* consume clicks on content */ },
            content = safeContent,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun QzdsInfoDialogBody(
    modifier: Modifier,
    content: QzdsInfoDialogContent,
    onDismiss: () -> Unit = {}
) {
    Box(modifier.padding(QzdsPrimitiveSpacing.Sm)) {
        // Outer purple gradient container
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)),
                    shape = QzdsPrimitiveShape.Lg
                )
                .border(
                    QzdsPrimitiveSpacing.Xxxs,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            QzdsPrimitiveColors.White.copy(alpha = 0.3F),
                            QzdsPrimitiveColors.White.copy(alpha = 0.1F)
                        )
                    ),
                    QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            // Inner white content container
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
                    .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveShape.Lg)
            ) {
                // Yellow header strip with title
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(QzdsPrimitiveSpacing.Xxl)
                        .background(
                            QzdsPrimitiveColors.Yellow500,
                            shape = QzdsTheme.bottomSheet.containerShape
                        )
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
                                        colors = listOf(
                                            QzdsPrimitiveColors.Yellow100.copy(alpha = 0.42F),
                                            QzdsPrimitiveColors.Transparent
                                        ),
                                        center = size.center,
                                        radius = biggerDimension / 2.5f,
                                        colorStops = listOf(0f, 0.95f)
                                    )
                                }
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        content.title.uppercase(),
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
                        model = content.iconRes,
                        contentDescription = "${content.title} icon",
                        modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
                    )
                }

                // Content below header
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = QzdsPrimitiveSpacing.Xxl)
                        .padding(top = QzdsPrimitiveSpacing.Md)
                        .padding(horizontal = QzdsPrimitiveSpacing.Md)
                ) {
                    Text(
                        content.message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = QzdsPrimitiveSpacing.Sm),
                        style = QzdsTheme.typography.body1,
                        color = QzdsPrimitiveColors.Black600,
                        textAlign = TextAlign.Center
                    )

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(QzdsPrimitiveSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        QzdsGameButton(
                            Modifier
                                .fillMaxWidth()
                                .height(QzdsPrimitiveIconSize.Xxl),
                            QzdsGameButtonUiState(
                                text = content.buttonText.uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = content.buttonColor,
                                textGlow = false
                            )
                        ) {
                            onDismiss()
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun QzdsInfoDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsInfoDialog(
            content = QzdsInfoDialogContent.sample,
            hazeState = haze,
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun QzdsInfoDialogBodyPreview() {
    QzdsInfoDialogBody(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        content = QzdsInfoDialogContent(
            title = "Success!",
            message = "Your action was completed successfully.",
            buttonText = "Awesome"
        )
    )
}
