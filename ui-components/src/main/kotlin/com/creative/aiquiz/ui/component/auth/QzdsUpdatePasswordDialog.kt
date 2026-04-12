package com.creative.aiquiz.ui.component.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import coil3.compose.AsyncImage
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.res.stringResource
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState

@Composable
fun QzdsUpdatePasswordDialog(
    uiState: QzdsUpdatePasswordUiState,
    onUpdatePassword: (newPassword: String, confirmPassword: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    QzdsUpdatePasswordForm(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(QzdsPrimitiveSpacing.Md)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { /* consume clicks on content */ },
        uiState = uiState,
        onUpdatePassword = onUpdatePassword,
        onDismiss = onDismiss
    )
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
                        stringResource(R.string.update_password).uppercase(),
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
                        contentDescription = "Update password",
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
                    AnimatedVisibility(
                        visible = uiState.errorMessage != null,
                        enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) + expandVertically(tween(QzdsPrimitiveMotion.MEDIUM)),
                        exit = fadeOut(tween(QzdsPrimitiveMotion.SHORT)) + shrinkVertically(tween(QzdsPrimitiveMotion.SHORT))
                    ) {
                        Text(
                            uiState.errorMessage.orEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = QzdsPrimitiveSpacing.Xs),
                            style = QzdsTheme.typography.body2,
                            color = QzdsPrimitiveColors.Red500,
                            textAlign = TextAlign.Center
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.successMessage != null,
                        enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) + expandVertically(tween(QzdsPrimitiveMotion.MEDIUM)),
                        exit = fadeOut(tween(QzdsPrimitiveMotion.SHORT)) + shrinkVertically(tween(QzdsPrimitiveMotion.SHORT))
                    ) {
                        Text(
                            uiState.successMessage.orEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = QzdsPrimitiveSpacing.Xs),
                            style = QzdsTheme.typography.body2,
                            color = QzdsPrimitiveColors.Green500,
                            textAlign = TextAlign.Center
                        )
                    }

                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = QzdsPrimitiveColors.Black900,
                        unfocusedTextColor = QzdsPrimitiveColors.Black900,
                        focusedBorderColor = QzdsPrimitiveColors.Purple500,
                        unfocusedBorderColor = QzdsPrimitiveColors.Black600.copy(alpha = 0.3f),
                        focusedLabelColor = QzdsPrimitiveColors.Purple500,
                        unfocusedLabelColor = QzdsPrimitiveColors.Black600,
                        focusedPlaceholderColor = QzdsPrimitiveColors.Black600,
                        unfocusedPlaceholderColor = QzdsPrimitiveColors.Black600,
                        cursorColor = QzdsPrimitiveColors.Purple500
                    )

                    // New password field
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password", style = QzdsTheme.typography.caption1) },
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
                        shape = QzdsPrimitiveShape.Md,
                        colors = textFieldColors,
                        textStyle = QzdsTheme.typography.body2,
                        enabled = !uiState.isLoading
                    )

                    Spacer(Modifier.height(QzdsPrimitiveSpacing.Xs))

                    // Confirm password field
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text(stringResource(R.string.confirm_password), style = QzdsTheme.typography.caption1) },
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
                        shape = QzdsPrimitiveShape.Md,
                        colors = textFieldColors,
                        textStyle = QzdsTheme.typography.body2,
                        enabled = !uiState.isLoading
                    )

                    // Action buttons
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = QzdsPrimitiveSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedContent(
                            targetState = uiState.isLoading,
                            transitionSpec = { fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) togetherWith fadeOut(tween(QzdsPrimitiveMotion.SHORT)) },
                            label = "updatePw_loading"
                        ) { isLoading ->
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = QzdsPrimitiveColors.Purple500,
                                    modifier = Modifier.size(QzdsPrimitiveIconSize.Xxl)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)) {
                                    QzdsGameButton(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(QzdsPrimitiveIconSize.Xxl),
                                        QzdsGameButtonUiState(
                                            text = "UPDATE PASSWORD",
                                            iconUrl = null,
                                            iconRes = null,
                                            color = QzdsPrimitiveColors.Purple500,
                                            textGlow = false
                                        )
                                    ) {
                                        onUpdatePassword(newPassword, confirmPassword)
                                    }

                                    QzdsGameButton(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(QzdsPrimitiveIconSize.Xxl),
                                        QzdsGameButtonUiState(
                                            text = "CANCEL",
                                            iconUrl = null,
                                            iconRes = null,
                                            color = QzdsPrimitiveColors.Grey700,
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
    }
}

@Preview
@Composable
private fun QzdsUpdatePasswordDialogPreview() {
    QzdsUpdatePasswordDialog(
        uiState = QzdsUpdatePasswordUiState(),
        onUpdatePassword = { _, _ -> },
        onDismiss = {},
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Md)
    )
}

@Preview
@Composable
private fun QzdsUpdatePasswordDialogErrorPreview() {
    QzdsUpdatePasswordDialog(
        uiState = QzdsUpdatePasswordUiState(errorMessage = "Passwords do not match"),
        onUpdatePassword = { _, _ -> },
        onDismiss = {},
        modifier = Modifier.padding(QzdsPrimitiveSpacing.Md)
    )
}
