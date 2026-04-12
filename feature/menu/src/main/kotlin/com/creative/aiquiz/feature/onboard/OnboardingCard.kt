package com.creative.aiquiz.feature.onboard

import android.content.Context
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.ui.component.dialog.QzdsDialogCard
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsTheme

private fun OnboardingUiState.descriptionRes(): Int = when (this) {
    is OnboardingUiState.Welcome -> R.string.onboarding_welcome_description
    is OnboardingUiState.Sync -> R.string.onboarding_sync_description
    is OnboardingUiState.Notification -> R.string.onboarding_notification_description
    is OnboardingUiState.Ready -> R.string.onboarding_ready_description
}

private fun OnboardingUiState.headerConfig(): OnboardHeaderConfig = when (this) {
    is OnboardingUiState.Welcome -> OnboardHeaderConfig(
        titleRes = R.string.onboarding_welcome_title,
        color = QzdsPrimitiveColors.Purple500,
        glowColor = QzdsPrimitiveColors.Purple100,
        iconRes = R.drawable.ic_app_logo
    )
    is OnboardingUiState.Sync -> OnboardHeaderConfig(
        titleRes = R.string.onboarding_sync_title,
        color = QzdsPrimitiveColors.Blue500,
        glowColor = QzdsPrimitiveColors.Blue100,
        iconRes = R.drawable.ic_login
    )
    is OnboardingUiState.Notification -> OnboardHeaderConfig(
        titleRes = R.string.onboarding_notification_title,
        color = QzdsPrimitiveColors.Yellow500,
        glowColor = QzdsPrimitiveColors.Yellow100,
        iconRes = R.drawable.ic_bell_notification
    )
    is OnboardingUiState.Ready -> OnboardHeaderConfig(
        titleRes = R.string.onboarding_ready_title,
        color = QzdsPrimitiveColors.Green500,
        glowColor = QzdsPrimitiveColors.Green100,
        iconRes = R.drawable.ic_trophy
    )
}

@Composable
internal fun OnboardingCard(
    uiState: OnboardingUiState,
    onNextStep: () -> Unit,
    onSkipStep: () -> Unit,
    onSignInWithGoogle: (Context) -> Unit,
    onFinish: () -> Unit,
    notificationPermissionLauncher: () -> Unit,
) {
    val headerConfig = uiState.headerConfig()

    QzdsDialogCard(
        headerTitle = stringResource(headerConfig.titleRes),
        headerColor = headerConfig.color,
        headerGlowColor = headerConfig.glowColor,
        headerIconRes = headerConfig.iconRes,
    ) {
        Text(
            text = stringResource(remember { uiState.descriptionRes() }),
            style = QzdsTheme.typography.body1,
            color = QzdsPrimitiveColors.Black600,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Sm)
        )
        Spacer(Modifier.height(QzdsPrimitiveSpacing.Lg))
        StepActions(
            uiState = uiState,
            onNextStep = onNextStep,
            onSkipStep = onSkipStep,
            onSignInWithGoogle = onSignInWithGoogle,
            onFinish = onFinish,
            notificationPermissionLauncher = notificationPermissionLauncher
        )
    }
}

private val NoOp: () -> Unit = {}

@Preview
@Composable
private fun OnboardingCardWelcomePreview() {
    OnboardingCard(
        uiState = OnboardingUiState.Welcome,
        onNextStep = NoOp,
        onSkipStep = NoOp,
        onSignInWithGoogle = {},
        onFinish = NoOp,
        notificationPermissionLauncher = NoOp,
    )
}

@Preview
@Composable
private fun OnboardingCardSyncPreview() {
    OnboardingCard(
        uiState = OnboardingUiState.Sync(),
        onNextStep = NoOp,
        onSkipStep = NoOp,
        onSignInWithGoogle = {},
        onFinish = NoOp,
        notificationPermissionLauncher = NoOp,
    )
}

@Preview
@Composable
private fun OnboardingCardSyncSignedInPreview() {
    OnboardingCard(
        uiState = OnboardingUiState.Sync(status = SyncStatus.SIGNED_IN),
        onNextStep = NoOp,
        onSkipStep = NoOp,
        onSignInWithGoogle = {},
        onFinish = NoOp,
        notificationPermissionLauncher = NoOp,
    )
}

@Preview
@Composable
private fun OnboardingCardSyncSigningInPreview() {
    OnboardingCard(
        uiState = OnboardingUiState.Sync(status = SyncStatus.SIGNING_IN),
        onNextStep = NoOp,
        onSkipStep = NoOp,
        onSignInWithGoogle = {},
        onFinish = NoOp,
        notificationPermissionLauncher = NoOp,
    )
}

@Preview
@Composable
private fun OnboardingCardNotificationPreview() {
    OnboardingCard(
        uiState = OnboardingUiState.Notification(),
        onNextStep = NoOp,
        onSkipStep = NoOp,
        onSignInWithGoogle = {},
        onFinish = NoOp,
        notificationPermissionLauncher = NoOp,
    )
}

@Preview
@Composable
private fun OnboardingCardNotificationEnabledPreview() {
    OnboardingCard(
        uiState = OnboardingUiState.Notification(isEnabled = true),
        onNextStep = NoOp,
        onSkipStep = NoOp,
        onSignInWithGoogle = {},
        onFinish = NoOp,
        notificationPermissionLauncher = NoOp,
    )
}

@Preview
@Composable
private fun OnboardingCardReadyPreview() {
    OnboardingCard(
        uiState = OnboardingUiState.Ready,
        onNextStep = NoOp,
        onSkipStep = NoOp,
        onSignInWithGoogle = {},
        onFinish = NoOp,
        notificationPermissionLauncher = NoOp,
    )
}
