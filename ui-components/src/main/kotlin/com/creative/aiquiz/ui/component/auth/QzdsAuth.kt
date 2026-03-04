package com.creative.aiquiz.ui.component.auth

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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.theme.Black600
import com.creative.aiquiz.theme.Blue500
import com.creative.aiquiz.theme.Grey700
import com.creative.aiquiz.theme.IconSizeSmallPlus
import com.creative.aiquiz.theme.IconSizeXXL
import com.creative.aiquiz.theme.Purple50
import com.creative.aiquiz.theme.Purple500
import com.creative.aiquiz.theme.Purple600
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.Red500
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXL
import com.creative.aiquiz.theme.SpaceXXXS
import com.creative.aiquiz.theme.Transparent
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.Yellow100
import com.creative.aiquiz.theme.Yellow500
import com.creative.aiquiz.theme.typographyBody1
import com.creative.aiquiz.theme.typographySubtitle2

@Composable
fun QzdsAuth(
    modifier: Modifier,
    uiState: QzdsAuthUiState,
    onSignIn: () -> Unit = {},
    onEmailSignIn: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    Box(modifier.padding(SpaceSmall)) {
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
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = White, shape = RoundedCornerShape(RadiusLarge))
                    .border(SpaceXXXS, White.copy(alpha = 0.2F), RoundedCornerShape(RadiusLarge))
            ) {
                // Yellow header strip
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
                        uiState.title.uppercase(),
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
                        model = R.drawable.ic_login,
                        null,
                        Modifier.size(IconSizeSmallPlus)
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
                        uiState.message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = SpaceSmall),
                        style = typographyBody1,
                        color = Black600,
                        textAlign = TextAlign.Center
                    )

                    // Error message
                    if (uiState.errorMessage != null) {
                        Text(
                            uiState.errorMessage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = SpaceXS),
                            style = typographyBody1,
                            color = Red500,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Action buttons or loading indicator
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(SpaceMedium),
                        verticalArrangement = Arrangement.spacedBy(SpaceSmall),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (uiState.isAuthenticating) {
                            // Loading indicator
                            CircularProgressIndicator(
                                color = Purple500,
                                modifier = Modifier.size(48.dp)
                            )
                        } else {

                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(IconSizeXXL),
                                QzdsGameButtonUiState(
                                    text = uiState.signInButtonText.uppercase(),
                                    iconUrl = null,
                                    iconRes = null,
                                    color = Purple500,
                                    textGlow = false
                                )
                            ) {
                                onSignIn.invoke()
                            }

                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(IconSizeXXL),
                                QzdsGameButtonUiState(
                                    text = uiState.emailSignInButtonText.uppercase(),
                                    iconUrl = null,
                                    iconRes = null,
                                    color = Blue500,
                                    textGlow = false
                                )
                            ) {
                                onEmailSignIn.invoke()
                            }

                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(IconSizeXXL),
                                QzdsGameButtonUiState(
                                    text = uiState.dismissButtonText.uppercase(),
                                    iconUrl = null,
                                    iconRes = null,
                                    color = Grey700,
                                    textGlow = false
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
            .wrapContentHeight(),
        QzdsAuthUiState(
            title = "Sync Your Progress",
            message = "Sign in with Google to sync your game progress across devices and compete on the global leaderboard.",
            signInButtonText = "Sign in with Google",
            emailSignInButtonText = "Sign in with Email",
            dismissButtonText = "Continue as Guest",
            isAuthenticating = false,
            errorMessage = null
        )
    )
}

@Preview
@Composable
private fun QzdsAuthAuthenticatingPreview() {
    QzdsAuth(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        QzdsAuthUiState(
            title = "Sync Your Progress",
            message = "Sign in with Google to sync your game progress across devices and compete on the global leaderboard.",
            signInButtonText = "Sign in with Google",
            emailSignInButtonText = "Sign in with Email",
            dismissButtonText = "Continue as Guest",
            isAuthenticating = true,
            errorMessage = null
        )
    )
}

@Preview
@Composable
private fun QzdsAuthErrorPreview() {
    QzdsAuth(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        QzdsAuthUiState(
            title = "Sync Your Progress",
            message = "Sign in with Google to sync your game progress across devices and compete on the global leaderboard.",
            signInButtonText = "Sign in with Google",
            emailSignInButtonText = "Sign in with Email",
            dismissButtonText = "Continue as Guest",
            isAuthenticating = false,
            errorMessage = "Sign in failed. Please try again."
        )
    )
}
