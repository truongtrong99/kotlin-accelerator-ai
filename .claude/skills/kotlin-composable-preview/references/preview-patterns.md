# Preview Patterns Reference

Project-specific patterns for Jetpack Compose @Preview functions.

## Pattern 1: Simple Single-State Preview

For components with simple parameters and no complex states.

```kotlin
@Preview
@Composable
private fun QzdsGameButtonPreview() {
    Box(Modifier.background(Black).fillMaxSize()) {
        QzdsGameButton(
            Modifier.align(Alignment.Center)
                .width(300.dp).height(45.dp),
            QzdsGameButtonUiState(
                text = "CHƠI NGAY",
                iconUrl = null,
                iconRes = null,
                color = Purple700,
                isEnable = true,
                textGlow = true
            )
        )
    }
}
```

## Pattern 2: Multi-State Previews (Sealed Class)

For components with sealed class states - create separate preview for each state.

```kotlin
@Preview
@Composable
private fun QzdsSyncIndicatorSyncingPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Syncing
    )
}

@Preview
@Composable
private fun QzdsSyncIndicatorSuccessPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Success("Synced successfully!")
    )
}

@Preview
@Composable
private fun QzdsSyncIndicatorErrorPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Error("Sync failed")
    )
}
```

## Pattern 3: Variant Column Preview

For showing multiple configurations in one preview (enums, tiers).

```kotlin
@Preview
@Composable
fun QzdsAvatarPreview() {
    Column(
        modifier = Modifier.padding(SpaceXS),
        verticalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        QzdsAvatar(
            Modifier.size(IconSizeHuge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan",
                level = "CẤP 100",
                tier = UserProfileTier.MY_PROFILE.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        QzdsAvatar(
            Modifier.size(IconSizeHuge), UserProfileUiState(
                avatarUrl = null,
                name = "Dan", level = "CẤP 100", tier = UserProfileTier.GOLD.displayName,
                percentile = 0.5F, totalMoney = ""
            )
        )
        // ... more variants
    }
}
```

## Pattern 4: Dialog Previews with States

For dialog components with loading/error/success states.

```kotlin
@Preview
@Composable
private fun QzdsAuthDialogPreview() {
    QzdsAuthDialog(
        uiState = QzdsAuthDialogUiState(
            isAuthenticating = false,
            errorMessage = null
        ),
        onSignInClick = {},
        onDismiss = {}
    )
}

@Preview
@Composable
private fun QzdsAuthDialogAuthenticatingPreview() {
    QzdsAuthDialog(
        uiState = QzdsAuthDialogUiState(
            isAuthenticating = true,
            errorMessage = null
        ),
        onSignInClick = {},
        onDismiss = {}
    )
}

@Preview
@Composable
private fun QzdsAuthDialogErrorPreview() {
    QzdsAuthDialog(
        uiState = QzdsAuthDialogUiState(
            isAuthenticating = false,
            errorMessage = "Sign in failed. Please try again."
        ),
        onSignInClick = {},
        onDismiss = {}
    )
}
```

## Pattern 5: Preview with HazeState (Glassmorphism)

For components using Haze glassmorphism effects.

```kotlin
@Preview
@Composable
fun AnswerOptionPreview() {
    Box(Modifier.fillMaxSize()) {
        val hazeState = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(hazeState))

        Column(
            Modifier.fillMaxWidth().wrapContentHeight().align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(SpaceXS),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnswerOption(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                uiState = AnswerOptionUiState(
                    answerLabel = "A",
                    answerText = "Answer Text Option"
                ), hazeState
            )
            // ... more variants
        }
    }
}
```

## Pattern 6: Configuration Previews

For testing multiple device/theme configurations.

```kotlin
@Preview(name = "Default")
@Preview(name = "Large Font", fontScale = 1.5f)
@Preview(name = "Tablet", device = Devices.TABLET)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComponentMultiConfigPreview() {
    ComponentName(/* params */)
}
```

## Required Imports

```kotlin
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
// Theme imports
import aiquiz.ui.theme.Black
import aiquiz.ui.theme.SpaceXS
// Haze imports (when needed)
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.hazeSource
```

## Sample Data Guidelines

| Data Type | Example |
|-----------|---------|
| Names | "Dan", "Nguyễn Văn A" |
| Levels | "CẤP 1", "CẤP 100" |
| Money | "1,000,000 đ", "500,000" |
| Quiz text | "Thủ đô của Việt Nam là gì?" |
| Answers | "Hà Nội", "TP. Hồ Chí Minh" |
| Errors | "Sign in failed. Please try again." |
| Success | "Synced successfully!" |
