package com.creative.aiquiz.feature.game.popup.confirm_exit_game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.feature.game.dialog.content.ConfirmExitGameContent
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
internal fun ConfirmExitGameDialog(
    content: ConfirmExitGameContent?,
    hazeState: HazeState,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    DialogScaffold(
        content = content,
        hazeState = hazeState,
        onBackdropClick = onCancel
    ) { safeContent ->
        ConfirmExitGamePopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md)
                .clickable {  },
            content = safeContent,
            onConfirm = onConfirm,
            onCancel = onCancel
        )
    }
}

@Composable
internal fun ConfirmExitGamePopupContent(
    modifier: Modifier,
    content: ConfirmExitGameContent,
    onConfirm: () -> Unit = {},
    onCancel: () -> Unit = {}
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
                        ), verticalAlignment = Alignment.CenterVertically,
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
                        model = R.drawable.ic_x_circle, null, Modifier.size(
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
                    // Message text
                    Text(
                        content.message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = QzdsPrimitiveSpacing.Sm),
                        style = QzdsTheme.typography.body1,
                        color = QzdsPrimitiveColors.Black600,
                        textAlign = TextAlign.Center
                    )

                    // Guaranteed amount display
                    Row(Modifier
                        .fillMaxWidth()
                        .padding(vertical = QzdsPrimitiveSpacing.Xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_money,
                            null,
                            modifier = Modifier.size(QzdsPrimitiveIconSize.Lg)
                        )
                        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
                        Text(
                            content.guaranteedAmount,
                            style = QzdsTheme.typography.h3.copy(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    blurRadius = 6F, color = QzdsPrimitiveColors.Yellow300
                                )
                            ), color = QzdsPrimitiveColors.Yellow600,
                            modifier = Modifier
                                .wrapContentWidth()
                                .wrapContentHeight(),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Action buttons
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(QzdsPrimitiveSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
                    ) {

                        QzdsGameButton(
                            Modifier
                                .fillMaxWidth()
                                .height(QzdsPrimitiveIconSize.Xxl),
                            QzdsGameButtonUiState(
                                text = content.confirmButtonText.uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = QzdsPrimitiveColors.Red500,
                                textGlow = false
                            )
                        ) {
                            onConfirm.invoke()
                        }

                        QzdsGameButton(
                            Modifier
                                .fillMaxWidth()
                                .height(QzdsPrimitiveIconSize.Xxl),
                            QzdsGameButtonUiState(
                                text = content.cancelButtonText.uppercase(),
                                iconUrl = null,
                                iconRes = null,
                                color = QzdsPrimitiveColors.Green500,
                                textGlow = false
                            )
                        ) {
                            onCancel.invoke()
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ConfirmExitGameDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(haze))
        ConfirmExitGameDialog(
            content = ConfirmExitGameContent.sample,
            hazeState = haze,
            onConfirm = {},
            onCancel = {}
        )
    }
}
