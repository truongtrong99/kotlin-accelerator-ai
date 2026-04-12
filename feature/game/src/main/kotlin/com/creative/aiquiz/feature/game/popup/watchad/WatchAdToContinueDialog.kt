package com.creative.aiquiz.feature.game.popup.watchad

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.res.stringResource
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
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.R as GameR
import com.creative.aiquiz.ui.component.QzdsLinearProgress
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.feature.game.dialog.content.WatchAdContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay

@Composable
internal fun WatchAdDialog(
    content: WatchAdContent?,
    hazeState: HazeState,
    onWatchAd: () -> Unit,
    onTimeout: () -> Unit
) {
    DialogScaffold(content = content, hazeState = hazeState) { safeContent ->
        WatchAdPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md),
            content = safeContent,
            onWatchAdClick = onWatchAd,
            onTimeout = onTimeout
        )
    }
}

@Composable
internal fun WatchAdPopupContent(
    modifier: Modifier,
    content: WatchAdContent,
    onWatchAdClick: () -> Unit = {},
    onTimeout: () -> Unit = {}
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

    var currentTimeout by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val stepMs = 50L
        currentTimeout = content.timeout
        while (currentTimeout > 0L) {
            delay(stepMs)
            currentTimeout -= stepMs
        }
        onTimeout()
    }
    Column (
        modifier.padding(QzdsPrimitiveSpacing.Sm),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if(currentTimeout > 0L) {
            QzdsLinearProgress(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = QzdsPrimitiveSpacing.Xs)
                    .height(QzdsPrimitiveSpacing.Lg),
                currentTimeout * 1F / content.timeout
            )
        }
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
                    AsyncImage(
                        model = R.drawable.ic_lightning, stringResource(GameR.string.continue_icon), Modifier.size(
                            QzdsPrimitiveIconSize.SmPlus
                        )
                    )
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = QzdsPrimitiveSpacing.Xxl)
                        .padding(top = QzdsPrimitiveSpacing.Sm)
                        .padding(horizontal = QzdsPrimitiveSpacing.Sm)
                ) {
                    Text(
                        content.message,
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        color = QzdsPrimitiveColors.Black, style = QzdsTheme.typography.body1Bold,
                        textAlign = TextAlign.Center
                    )
                    QzdsGameButton(
                        Modifier
                            .padding(QzdsPrimitiveSpacing.Md)
                            .fillMaxWidth()
                            .height(QzdsPrimitiveIconSize.Xxl), QzdsGameButtonUiState(
                            text = content.buttonText.uppercase(), iconUrl = null,
                            iconRes = R.drawable.ic_play, color = QzdsPrimitiveColors.Purple400
                        )
                    ) {
                        onWatchAdClick()
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun WatchAdDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(haze))
        WatchAdDialog(
            content = WatchAdContent.sample,
            hazeState = haze,
            onWatchAd = {},
            onTimeout = {}
        )
    }
}
