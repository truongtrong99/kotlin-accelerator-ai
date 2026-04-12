package com.creative.aiquiz.feature.onboard

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import org.koin.androidx.compose.koinViewModel
import timber.log.Timber

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
internal fun OnboardingOverlay(hazeState: HazeState) {
    val viewModel: IMenuOnboardingViewModel = koinViewModel<MenuOnboardingViewModel>()
    val uiState by viewModel.onboardingState.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        Timber.d("Notification permission result: $granted")
        viewModel.onNotificationPermissionResult(granted)
    }

    AnimatedContent(
        targetState = uiState,
        transitionSpec = {
            (OnboardingOverlayTransitions.enter togetherWith OnboardingOverlayTransitions.exit).using(SizeTransform(clip = false))
        },
        contentKey = { it != null },
        contentAlignment = Alignment.Center,
        label = "OnboardingOverlay"
    ) { state ->
        if (state != null) {
            Column(
                modifier = Modifier.fillMaxSize().clickable {}
                    .hazeEffect(hazeState, style = defaultHazeStyle)
                    .padding(horizontal = QzdsPrimitiveSpacing.Md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    targetState = state,
                    transitionSpec = {
                        (fadeIn(tween(QzdsPrimitiveMotion.EMPHASIS)) togetherWith fadeOut(tween(QzdsPrimitiveMotion.EMPHASIS)))
                            .using(SizeTransform(clip = false))
                    },
                    contentKey = { it::class },
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                    label = "OnboardingStep"
                ) { animatedState ->
                    OnboardingCard(
                        uiState = animatedState,
                        onNextStep = viewModel::onNextOnboardingStep,
                        onSkipStep = viewModel::skipOnboardingStep,
                        onSignInWithGoogle = viewModel::signInWithGoogleForOnboarding,
                        onFinish = viewModel::onNextOnboardingStep,
                        notificationPermissionLauncher = remember {
                            {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.onNotificationPermissionResult(true)
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(QzdsPrimitiveSpacing.Lg))

                StepIndicator(
                    currentState = state,
                    modifier = Modifier.padding(bottom = QzdsPrimitiveSpacing.Md)
                )
            }
        }
    }
}
