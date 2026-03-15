# Component Patterns

Extracted from real code in `ui-components/`. Use these as structural templates.

---

## Display Component

Stateless. Takes a UiState data class + modifier. Uses token colors/spacing. No callbacks that mutate state.

**Source**: `AnswerOption.kt`, `QuestionPanel.kt`

```kotlin
// UiState — @Immutable when all fields are val primitives/stable types
@Immutable
data class QzdsScoreCardUiState(
    val label: String,
    val value: String,
    val isHighlighted: Boolean = false,
)

@Composable
fun QzdsScoreCard(
    modifier: Modifier = Modifier,        // ALWAYS first, ALWAYS has default
    uiState: QzdsScoreCardUiState,
    hazeState: HazeState,                 // accept from parent if glassmorphism needed
) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = QzdsPrimitiveSpacing.Md)
            .clip(QzdsPrimitiveShape.Lg)
            .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.2f), QzdsPrimitiveShape.Lg)
            .hazeEffect(hazeState, defaultHazeStyle)
            .background(QzdsPrimitiveColors.Black900.copy(alpha = 0.6f), QzdsPrimitiveShape.Lg)
            .padding(QzdsPrimitiveSpacing.Md)
    ) {
        Text(
            text = uiState.label,
            style = QzdsTheme.typography.caption1,
            color = QzdsPrimitiveColors.White.copy(alpha = 0.7f),
        )
        Text(
            text = uiState.value,
            style = QzdsTheme.typography.subtitle1,
            color = QzdsPrimitiveColors.White,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}
```

**Key rules**:
- `hazeState` flows in from parent, never created inside display component
- State-driven appearance via `LaunchedEffect(uiState)` + `mutableStateOf` for animated color transitions
- `QzdsPrimitiveSpacing.*` for all padding/size values

---

## Input Component

Has typed callback parameters. Touch target minimum 48dp (`QzdsPrimitiveSpacing.Xxxl`). No internal ViewModel state.

**Source**: `QzdsActionButton.kt`, `QzdsGameButton.kt`

```kotlin
@Composable
fun QzdsActionButton(
    modifier: Modifier,                   // no default — caller always sizes buttons
    iconRes: Int,
    contentDescription: String? = null,
    onClick: () -> Unit                   // typed lambda, not () -> Unit?
) {
    Box(
        modifier
            .size(QzdsPrimitiveIconSize.Xl)              // min 48dp = QzdsPrimitiveSpacing.Xxxl
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        QzdsPrimitiveColors.White.copy(alpha = 0.6F),
                        QzdsPrimitiveColors.White.copy(alpha = 0.1F),
                    )
                ),
                shape = QzdsPrimitiveShape.Full
            )
            .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveShape.Full)
            .clip(QzdsPrimitiveShape.Full)
            .clickable { onClick() }
    ) {
        AsyncImage(
            iconRes,
            contentDescription,
            Modifier.align(Alignment.Center).size(QzdsPrimitiveIconSize.Md)
        )
    }
}
```

**Key rules**:
- `clickable` after `clip` (correct touch ripple containment)
- Use `QzdsPrimitiveIconSize.*` for icon/button sizing (`Md`, `Lg`, `Xl`, `Xxl`)
- `UiState` class: `@Immutable data class QzdsGameButtonUiState(val text: String, val color: Color, ...)`

---

## Container Component

Accepts a content lambda slot. Generic type `T` for nullable content triggers enter/exit animations.

**Source**: `DialogScaffold.kt`

```kotlin
@Composable
fun <T : Any> QzdsSurfaceContainer(
    modifier: Modifier = Modifier,
    title: String,
    content: @Composable ColumnScope.() -> Unit   // slot pattern
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(QzdsPrimitiveColors.Black900, QzdsPrimitiveShape.Lg)
            .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.15f), QzdsPrimitiveShape.Lg)
            .padding(QzdsPrimitiveSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
    ) {
        Text(title, style = QzdsTheme.typography.subtitle2, color = QzdsPrimitiveColors.White)
        content()
    }
}
```

**Key rules**:
- Slot type matches layout scope: `BoxScope`, `ColumnScope`, `RowScope`, or plain `@Composable () -> Unit`
- Use `AnimatedVisibility` with nullable `T?` for show/hide containers
- `lastContent` pattern to hold state during exit animation (from `DialogScaffold`)

---

## Effect Component

`Modifier` extension function. Config as `@Immutable data class` with defaults. Drives animation via `Animatable`. Uses `trigger: Int` pattern — increment to fire.

**Source**: `QzdsGlitchEffect.kt`, `QzdsShakeEffect.kt`

```kotlin
// Config — always @Immutable, all fields have defaults
@Immutable
data class QzdsPulseConfig(
    val durationMillis: Int = QzdsPrimitiveMotion.Medium,   // use token, not raw Int
    val scaleMax: Float = 1.08f,
)

// Modifier extension — fun not @Composable
fun Modifier.qzdsPulseEffect(
    trigger: Int,
    config: QzdsPulseConfig = QzdsPulseConfig(),
): Modifier = composed {                           // 'composed' for stateful Modifier
    val scale = remember { Animatable(1f) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            scale.animateTo(
                targetValue = config.scaleMax,
                animationSpec = tween(config.durationMillis / 2, easing = QzdsPrimitiveMotion.EaseDecelerate)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(config.durationMillis / 2, easing = QzdsPrimitiveMotion.EaseAccelerate)
            )
        }
    }

    graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}
```

**Key rules**:
- Extension name: `qzds` prefix + camelCase verb + `Effect` suffix
- `composed {}` (not `@Composable`) for `Modifier` that needs `remember`/`LaunchedEffect`
- `drawWithContent` for canvas-level effects (glitch, shimmer); `graphicsLayer` for transform effects (shake, pulse)
- Never hardcode duration Int — use `QzdsPrimitiveMotion.*` constants

---

## Dialog Component

Wraps `DialogScaffold`. Content state is `@Immutable data class` with `companion object { val sample = ... }`. Body composable split from wrapper.

**Source**: `QzdsInfoDialog.kt`, `DialogScaffold.kt`

```kotlin
// Content state — @Immutable, companion sample for previews
@Immutable
data class QzdsConfirmDialogContent(
    val title: String,
    val message: String,
    val confirmText: String = "Confirm",
    val cancelText: String = "Cancel",
    val confirmColor: Color = QzdsPrimitiveColors.Blue500,
) {
    companion object {
        val sample = QzdsConfirmDialogContent(
            title = "Are you sure?",
            message = "This action cannot be undone."
        )
    }
}

// Wrapper — nullable content drives show/hide via DialogScaffold
@Composable
fun QzdsConfirmDialog(
    content: QzdsConfirmDialogContent?,   // null = hidden
    hazeState: HazeState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    DialogScaffold(
        content = content,
        hazeState = hazeState,
        onBackdropClick = onDismiss
    ) { safeContent ->
        QzdsConfirmDialogBody(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md)
                .clickable { },             // consume clicks — prevent backdrop dismiss
            content = safeContent,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
        )
    }
}

// Body — pure display, testable without DialogScaffold
@Composable
fun QzdsConfirmDialogBody(
    modifier: Modifier,
    content: QzdsConfirmDialogContent,
    onConfirm: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    Box(modifier.padding(QzdsPrimitiveSpacing.Sm)) {
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)),
                    shape = QzdsPrimitiveShape.Lg
                )
                .border(
                    QzdsPrimitiveSpacing.Xxxs,
                    brush = Brush.verticalGradient(
                        listOf(QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.1F))
                    ),
                    QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            // Inner white card, yellow header row, content column, action buttons
        }
    }
}
```

**Key rules**:
- Always split into `QzdsXxxDialog` (wrapper with `DialogScaffold`) and `QzdsXxxDialogBody` (pure composable)
- `QzdsGameButton` for primary CTA; use `content.buttonColor` not hardcoded Color
- `HazeState` from parent, not `rememberHazeState()` inside dialog
