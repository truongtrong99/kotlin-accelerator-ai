package com.creative.aiquiz.feature.onboard

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState

@Composable
internal fun StepActions(
    uiState: OnboardingUiState,
    onNextStep: () -> Unit,
    onSkipStep: () -> Unit,
    onSignInWithGoogle: (Context) -> Unit,
    onFinish: () -> Unit,
    notificationPermissionLauncher: () -> Unit
) {
    val context = LocalContext.current

    AnimatedContent(
        targetState = uiState,
        transitionSpec = {
            (fadeIn(tween(QzdsPrimitiveMotion.LONG)) + scaleIn(tween(QzdsPrimitiveMotion.LONG), initialScale = 0.92f))
                .togetherWith(fadeOut(tween(QzdsPrimitiveMotion.LONG)) + scaleOut(tween(QzdsPrimitiveMotion.LONG), targetScale = 1.08f))
                .using(SizeTransform(clip = false))
        },
        contentKey = { it::class },
        label = "step_actions_transition"
    ) { state ->
        when (state) {
            is OnboardingUiState.Welcome -> {
                OnboardingButton(
                    text = stringResource(R.string.onboarding_next),
                    color = QzdsPrimitiveColors.Purple500,
                    textGlow = true,
                    onClick = onNextStep
                )
            }

            is OnboardingUiState.Sync -> {
                val isSigningIn = state.status == SyncStatus.SIGNING_IN
                AnimatedContent(
                    targetState = state.status,
                    transitionSpec = {
                        (fadeIn(tween(QzdsPrimitiveMotion.LONG)) + scaleIn(tween(QzdsPrimitiveMotion.LONG), initialScale = 0.92f))
                            .togetherWith(fadeOut(tween(QzdsPrimitiveMotion.LONG)) + scaleOut(tween(QzdsPrimitiveMotion.LONG), targetScale = 1.08f))
                    },
                    label = "sync_button_state"
                ) { status ->
                    if (status != SyncStatus.SIGNED_IN) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if(isSigningIn) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = QzdsPrimitiveColors.Blue500,
                                    trackColor = QzdsPrimitiveColors.Blue100,
                                    strokeCap = StrokeCap.Round
                                )
                                Spacer(
                                    Modifier.height(
                                        QzdsPrimitiveSpacing.Sm2
                                    )
                                )
                            }
                            QzdsGameButton(
                                modifier = Modifier.fillMaxWidth().height(QzdsPrimitiveIconSize.Xxl),
                                uiState = QzdsGameButtonUiState(
                                    text = if (isSigningIn) stringResource(R.string.signing_in).uppercase()
                                    else stringResource(R.string.sign_in_with_google).uppercase(),
                                    color = QzdsPrimitiveColors.Blue500,
                                    isEnable = !isSigningIn
                                ),
                                onClick = {
                                    onSignInWithGoogle.invoke(context)
                                }
                            )
                            AnimatedVisibility(
                                visible = !isSigningIn,
                                enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) + expandVertically(),
                                exit = fadeOut(tween(QzdsPrimitiveMotion.MEDIUM)) + shrinkVertically()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(modifier = Modifier.height(QzdsPrimitiveSpacing.Sm2))
                                    OnboardingSkipButton(
                                        text = stringResource(R.string.onboarding_skip),
                                        isEnable = true,
                                        onClick = onSkipStep
                                    )
                                }
                            }
                        }
                    } else {
                        OnboardingButton(
                            text = stringResource(R.string.onboarding_next),
                            color = QzdsPrimitiveColors.Purple500,
                            textGlow = true,
                            onClick = onNextStep
                        )
                    }
                }
            }

            is OnboardingUiState.Notification -> {
                AnimatedContent(
                    targetState = state.isEnabled,
                    transitionSpec = {
                        (fadeIn(tween(QzdsPrimitiveMotion.LONG)) + scaleIn(tween(QzdsPrimitiveMotion.LONG), initialScale = 0.92f))
                            .togetherWith(fadeOut(tween(QzdsPrimitiveMotion.LONG)) + scaleOut(tween(QzdsPrimitiveMotion.LONG), targetScale = 1.08f))
                    },
                    label = "notification_button_state"
                ) { isEnabled ->
                    if (!isEnabled) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            QzdsGameButton(
                                modifier = Modifier.fillMaxWidth().height(QzdsPrimitiveIconSize.Xxl),
                                uiState = QzdsGameButtonUiState(
                                    text = stringResource(R.string.onboarding_enable_notifications).uppercase(),
                                    color = QzdsPrimitiveColors.Blue500
                                ),
                                onClick = {
                                    notificationPermissionLauncher()
                                }
                            )
                            Spacer(modifier = Modifier.height(QzdsPrimitiveSpacing.Sm2))
                            OnboardingSkipButton(
                                text = stringResource(R.string.onboarding_maybe_later),
                                isEnable = true,
                                onClick = onSkipStep,
                            )
                        }
                    } else {
                        OnboardingButton(
                            text = stringResource(R.string.onboarding_next),
                            color = QzdsPrimitiveColors.Purple500,
                            textGlow = true,
                            onClick = onNextStep
                        )
                    }
                }
            }

            is OnboardingUiState.Ready -> {
                OnboardingButton(
                    text = stringResource(R.string.onboarding_get_started),
                    color = QzdsPrimitiveColors.Green500,
                    textGlow = true,
                    onClick = onFinish
                )
            }
        }
    }
}
