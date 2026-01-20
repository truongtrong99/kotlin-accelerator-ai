package com.creative.aiquiz.ui.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.ui.theme.Black600
import com.creative.aiquiz.ui.theme.Blue500
import com.creative.aiquiz.ui.theme.IconSizeSmallPlus
import com.creative.aiquiz.ui.theme.IconSizeXXL
import com.creative.aiquiz.ui.theme.Purple50
import com.creative.aiquiz.ui.theme.Purple600
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXL
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow100
import com.creative.aiquiz.ui.theme.Yellow500
import com.creative.aiquiz.ui.theme.typographyBody1
import com.creative.aiquiz.ui.theme.typographySubtitle2
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Generic info dialog content data.
 * Simple dialog with title, message, and single OK button.
 */
@Immutable
data class QzdsInfoDialogContent(
    val title: String,
    val message: String,
    val buttonText: String = "OK",
    val buttonColor: Color = Blue500,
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

/**
 * Generic info dialog with haze backdrop.
 * Uses DialogScaffold for consistent animations and blur effect.
 */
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
                .padding(SpaceMedium)
                .clickable { /* Prevent backdrop click propagation */ },
            content = safeContent,
            onDismiss = onDismiss
        )
    }
}

/**
 * Info dialog body content.
 * Follows design pattern from ConfirmExitGame and QzdsSignOutConfirm.
 */
@Composable
fun QzdsInfoDialogBody(
    modifier: Modifier,
    content: QzdsInfoDialogContent,
    onDismiss: () -> Unit = {}
) {
    Box(modifier.padding(SpaceSmall)) {
        // Outer purple gradient container
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(Purple600, Purple50)),
                    shape = RoundedCornerShape(RadiusLarge)
                )
                .border(
                    SpaceXXXS,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            White.copy(alpha = 0.3F),
                            White.copy(alpha = 0.1F)
                        )
                    ),
                    RoundedCornerShape(RadiusLarge)
                )
                .padding(SpaceMedium)
        ) {
            // Inner white content container
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = White, shape = RoundedCornerShape(RadiusLarge))
                    .border(SpaceXXXS, White.copy(alpha = 0.2F), RoundedCornerShape(RadiusLarge))
            ) {
                // Yellow header strip with title
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(SpaceXXL)
                        .background(
                            Yellow500,
                            shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp)
                        )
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
                                        colors = listOf(
                                            Yellow100.copy(alpha = 0.42F),
                                            Transparent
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
                        color = White,
                        style = typographySubtitle2.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = White,
                                blurRadius = 4f
                            )
                        )
                    )
                    Spacer(Modifier.size(SpaceXS))
                    AsyncImage(
                        model = content.iconRes,
                        contentDescription = null,
                        modifier = Modifier.size(IconSizeSmallPlus)
                    )
                }

                // Content below header
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = SpaceXXL)
                        .padding(top = SpaceMedium)
                        .padding(horizontal = SpaceMedium)
                ) {
                    // Message text
                    Text(
                        content.message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = SpaceSmall),
                        style = typographyBody1,
                        color = Black600,
                        textAlign = TextAlign.Center
                    )

                    // OK button
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(SpaceMedium),
                        verticalArrangement = Arrangement.spacedBy(SpaceSmall),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        QzdsGameButton(
                            Modifier
                                .fillMaxWidth()
                                .height(IconSizeXXL),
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
