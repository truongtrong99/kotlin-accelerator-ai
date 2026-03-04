package com.creative.aiquiz.ui.component.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.theme.Black600
import com.creative.aiquiz.theme.Black900
import com.creative.aiquiz.theme.Green500
import com.creative.aiquiz.theme.Grey700
import com.creative.aiquiz.theme.IconSizeSmallPlus
import com.creative.aiquiz.theme.IconSizeXXL
import com.creative.aiquiz.theme.Purple50
import com.creative.aiquiz.theme.Purple500
import com.creative.aiquiz.theme.Purple600
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.RadiusMedium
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
import com.creative.aiquiz.theme.typographyBody2
import com.creative.aiquiz.theme.typographyCaption1
import com.creative.aiquiz.theme.typographySubtitle2
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun QzdsUpdatePasswordDialog(
    uiState: QzdsUpdatePasswordUiState?,
    hazeState: HazeState,
    onUpdatePassword: (newPassword: String, confirmPassword: String) -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = uiState != null,
        modifier = Modifier,
        enter = fadeIn(animationSpec = tween(easing = LinearEasing)),
        exit = fadeOut(animationSpec = tween(easing = LinearEasing))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .hazeEffect(hazeState, style = defaultHazeStyle)
        ) {
            uiState?.let {
                QzdsUpdatePasswordForm(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(SpaceMedium)
                        .clickable { },
                    uiState = it,
                    onUpdatePassword = onUpdatePassword,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
private fun QzdsUpdatePasswordForm(
    modifier: Modifier,
    uiState: QzdsUpdatePasswordUiState,
    onUpdatePassword: (newPassword: String, confirmPassword: String) -> Unit,
    onDismiss: () -> Unit
) {
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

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
                        "UPDATE PASSWORD",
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
                    // Error message
                    if (uiState.errorMessage != null) {
                        Text(
                            uiState.errorMessage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = SpaceXS),
                            style = typographyBody2,
                            color = Red500,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Success message
                    if (uiState.successMessage != null) {
                        Text(
                            uiState.successMessage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = SpaceXS),
                            style = typographyBody2,
                            color = Green500,
                            textAlign = TextAlign.Center
                        )
                    }

                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Black900,
                        unfocusedTextColor = Black900,
                        focusedBorderColor = Purple500,
                        unfocusedBorderColor = Black600.copy(alpha = 0.3f),
                        focusedLabelColor = Purple500,
                        unfocusedLabelColor = Black600,
                        focusedPlaceholderColor = Black600,
                        unfocusedPlaceholderColor = Black600,
                        cursorColor = Purple500
                    )

                    // New password field
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password", style = typographyCaption1) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        shape = RoundedCornerShape(RadiusMedium),
                        colors = textFieldColors,
                        textStyle = typographyBody2,
                        enabled = !uiState.isLoading
                    )

                    Spacer(Modifier.height(SpaceXS))

                    // Confirm password field
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password", style = typographyCaption1) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onUpdatePassword(newPassword, confirmPassword)
                            }
                        ),
                        shape = RoundedCornerShape(RadiusMedium),
                        colors = textFieldColors,
                        textStyle = typographyBody2,
                        enabled = !uiState.isLoading
                    )

                    // Action buttons
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = SpaceMedium),
                        verticalArrangement = Arrangement.spacedBy(SpaceSmall),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (uiState.isLoading) {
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
                                    text = "UPDATE PASSWORD",
                                    iconUrl = null,
                                    iconRes = null,
                                    color = Purple500,
                                    textGlow = false
                                )
                            ) {
                                onUpdatePassword(newPassword, confirmPassword)
                            }

                            QzdsGameButton(
                                Modifier
                                    .fillMaxWidth()
                                    .height(IconSizeXXL),
                                QzdsGameButtonUiState(
                                    text = "CANCEL",
                                    iconUrl = null,
                                    iconRes = null,
                                    color = Grey700,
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
}

@Preview
@Composable
private fun QzdsUpdatePasswordDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsUpdatePasswordDialog(
            uiState = QzdsUpdatePasswordUiState(),
            hazeState = haze,
            onUpdatePassword = { _, _ -> },
            onDismiss = {}
        )
    }
}

@Preview
@Composable
private fun QzdsUpdatePasswordDialogErrorPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(haze)
        )
        QzdsUpdatePasswordDialog(
            uiState = QzdsUpdatePasswordUiState(errorMessage = "Passwords do not match"),
            hazeState = haze,
            onUpdatePassword = { _, _ -> },
            onDismiss = {}
        )
    }
}
