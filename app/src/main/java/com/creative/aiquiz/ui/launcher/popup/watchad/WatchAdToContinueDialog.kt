package com.creative.aiquiz.ui.launcher.popup.watchad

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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.QzdsLinearProgress
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.game.dialog.content.WatchAdContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.ui.theme.Black
import com.creative.aiquiz.ui.theme.Blue500
import com.creative.aiquiz.ui.theme.IconSizeSmallPlus
import com.creative.aiquiz.ui.theme.IconSizeXXL
import com.creative.aiquiz.ui.theme.Mint500
import com.creative.aiquiz.ui.theme.Purple400
import com.creative.aiquiz.ui.theme.Purple50
import com.creative.aiquiz.ui.theme.Purple600
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXL
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyBody1Bold
import com.creative.aiquiz.ui.theme.typographySubtitle2
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay

/**
 * Created by dan on 13/10/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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
                .padding(SpaceMedium),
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
    var currentTimeout by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        currentTimeout = content.timeout
        while (currentTimeout > 0L) {
            currentTimeout -= 16L
            delay(16L)
        }
        onTimeout()
    }
    Column (
        modifier.padding(SpaceSmall),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if(currentTimeout > 0L) {
            QzdsLinearProgress(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = SpaceXS)
                    .height(SpaceLarge),
                currentTimeout * 1F / content.timeout
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(Purple600, Purple50)),
                    shape = RoundedCornerShape(RadiusLarge)
                )
                .border(
                    SpaceXXXS, brush = Brush.verticalGradient(colors = listOf(White.copy(alpha = 0.3F), White.copy(alpha = 0.1F))),
                    RoundedCornerShape(RadiusLarge)
                )
                .padding(SpaceMedium)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = White, shape = RoundedCornerShape(RadiusLarge))
                    .border(SpaceXXXS, White.copy(alpha = 0.2F), RoundedCornerShape(RadiusLarge))
            ) {
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(SpaceXXL)
                        .background(Blue500, shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp))
                        .innerShadow(
                            shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp),
                            shadow = Shadow(
                                radius = 8.dp,
                                color = White.copy(alpha = 0.64F),
                            )
                        )
                        .background(
                            brush = object : ShaderBrush() {
                                override fun createShader(size: Size): Shader {
                                    val biggerDimension = maxOf(size.height, size.width)
                                    return RadialGradientShader(
                                        colors = listOf(Mint500.copy(alpha = 0.86F), Transparent),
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
                        color = White,
                        style = typographySubtitle2.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = White,
                                blurRadius = 4f
                            )
                        )
                    )
                    AsyncImage(
                        model = R.drawable.ic_lightning, null, Modifier.size(
                            IconSizeSmallPlus
                        )
                    )
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = SpaceXXL)
                        .padding(top = SpaceSmall)
                        .padding(horizontal = SpaceSmall)
                ) {
                    Text(
                        content.message,
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        color = Black, style = typographyBody1Bold,
                        textAlign = TextAlign.Center
                    )
                    QzdsGameButton(
                        Modifier
                            .padding(SpaceMedium)
                            .fillMaxWidth()
                            .height(IconSizeXXL), QzdsGameButtonUiState(
                            text = content.buttonText.uppercase(), iconUrl = null,
                            iconRes = R.drawable.ic_play, color = Purple400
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