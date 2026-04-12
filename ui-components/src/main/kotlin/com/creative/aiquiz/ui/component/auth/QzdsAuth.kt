package com.creative.aiquiz.ui.component.auth

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState

@Composable
fun QzdsAuth(
    modifier: Modifier,
    onSignIn: (Context) -> Unit = {},
    onEmailSignIn: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val context = LocalContext.current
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
                // Yellow header strip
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
                        stringResource(R.string.sync_your_progress).uppercase(),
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
                        model = R.drawable.ic_login,
                        contentDescription = stringResource(R.string.sync_your_progress),
                        Modifier.size(QzdsPrimitiveIconSize.SmPlus)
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
                    // Message text
                    Text(
                        stringResource(R.string.sync_progress_message),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = QzdsPrimitiveSpacing.Sm),
                        style = QzdsTheme.typography.body1,
                        color = QzdsPrimitiveColors.Black600,
                        textAlign = TextAlign.Center
                    )

                    // Action buttons or loading indicator
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(QzdsPrimitiveSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
                        ) {
                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(QzdsPrimitiveIconSize.Xxl),
                                QzdsGameButtonUiState(
                                    text = stringResource(R.string.sign_in_with_google).uppercase(),
                                    color = QzdsPrimitiveColors.Purple500,
                                )
                            ) {
                                onSignIn.invoke(context)
                            }

                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(QzdsPrimitiveIconSize.Xxl),
                                QzdsGameButtonUiState(
                                    text = stringResource(R.string.sign_in_with_email).uppercase(),
                                    color = QzdsPrimitiveColors.Blue500,
                                )
                            ) {
                                onEmailSignIn.invoke()
                            }

                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(QzdsPrimitiveIconSize.Xxl),
                                QzdsGameButtonUiState(
                                    text = stringResource(R.string.continue_as_guest).uppercase(),
                                    color = QzdsPrimitiveColors.Grey700,
                                )
                            ) {
                                onDismiss.invoke()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun QzdsAuthPreview() {
    QzdsAuth(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    )
}
