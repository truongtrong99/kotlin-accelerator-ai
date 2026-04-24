# Component Patterns

Structural templates for each component type. Use `{P}` (detected prefix from Step 2) in all names.

**Before writing code**: scan existing components in the UI module to discover project-specific patterns:
```
Glob: **/ui/component/**/*.kt
```

---

## Display Component

Stateless. Takes a UiState data class + modifier. Uses token colors/spacing. No callbacks that mutate state.

```kotlin
// UiState — @Immutable when all fields are val primitives/stable types
@Immutable
data class {P}ScoreCardUiState(
    val label: String,
    val value: String,
    val isHighlighted: Boolean = false,
)

@Composable
fun {P}ScoreCard(
    modifier: Modifier = Modifier,        // ALWAYS first, ALWAYS has default
    uiState: {P}ScoreCardUiState,
    hazeState: HazeState,                 // accept from parent if glassmorphism needed
) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = {P}PrimitiveSpacing.Md)
            .clip({P}PrimitiveShape.Lg)
            .border({P}PrimitiveSpacing.Xxxs, {P}PrimitiveColors.White.copy(alpha = 0.2f), {P}PrimitiveShape.Lg)
            .hazeEffect(hazeState, defaultHazeStyle)
            .background({P}PrimitiveColors.Black900.copy(alpha = 0.6f), {P}PrimitiveShape.Lg)
            .padding({P}PrimitiveSpacing.Md)
    ) {
        Text(
            text = uiState.label,
            style = {P}Theme.typography.caption1,
            color = {P}PrimitiveColors.White.copy(alpha = 0.7f),
        )
        Text(
            text = uiState.value,
            style = {P}Theme.typography.subtitle1,
            color = {P}PrimitiveColors.White,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}
```

**Key rules**:
- `hazeState` flows in from parent, never created inside display component
- State-driven appearance via `LaunchedEffect(uiState)` + `mutableStateOf` for animated color transitions
- `{P}PrimitiveSpacing.*` for all padding/size values

---

## Input Component

Has typed callback parameters. Touch target minimum 48dp (`{P}PrimitiveSpacing.Xxxl`). No internal ViewModel state.

```kotlin
@Composable
fun {P}ActionButton(
    modifier: Modifier,                   // no default — caller always sizes buttons
    iconRes: Int,
    contentDescription: String? = null,
    onClick: () -> Unit                   // typed lambda, not () -> Unit?
) {
    Box(
        modifier
            .size({P}PrimitiveIconSize.Xl)              // min 48dp
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        {P}PrimitiveColors.White.copy(alpha = 0.6F),
                        {P}PrimitiveColors.White.copy(alpha = 0.1F),
                    )
                ),
                shape = {P}PrimitiveShape.Full
            )
            .border({P}PrimitiveSpacing.Xxxs, {P}PrimitiveColors.White.copy(alpha = 0.1F), {P}PrimitiveShape.Full)
            .clip({P}PrimitiveShape.Full)
            .clickable { onClick() }
    ) {
        AsyncImage(
            iconRes,
            contentDescription,
            Modifier.align(Alignment.Center).size({P}PrimitiveIconSize.Md)
        )
    }
}
```

**Key rules**:
- `clickable` after `clip` (correct touch ripple containment)
- Use `{P}PrimitiveIconSize.*` for icon/button sizing (`Md`, `Lg`, `Xl`, `Xxl`)
- `UiState` class: `@Immutable data class {P}GameButtonUiState(val text: String, val color: Color, ...)`

---

## Container Component

Accepts a content lambda slot. Generic type `T` for nullable content triggers enter/exit animations.

```kotlin
@Composable
fun <T : Any> {P}SurfaceContainer(
    modifier: Modifier = Modifier,
    title: String,
    content: @Composable ColumnScope.() -> Unit   // slot pattern
) {
    Column(
        modifier
            .fillMaxWidth()
            .background({P}PrimitiveColors.Black900, {P}PrimitiveShape.Lg)
            .border({P}PrimitiveSpacing.Xxxs, {P}PrimitiveColors.White.copy(alpha = 0.15f), {P}PrimitiveShape.Lg)
            .padding({P}PrimitiveSpacing.Md),
        verticalArrangement = Arrangement.spacedBy({P}PrimitiveSpacing.Sm)
    ) {
        Text(title, style = {P}Theme.typography.subtitle2, color = {P}PrimitiveColors.White)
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

```kotlin
// Config — always @Immutable, all fields have defaults
@Immutable
data class {P}PulseConfig(
    val durationMillis: Int = {P}PrimitiveMotion.MEDIUM,   // use token, not raw Int
    val scaleMax: Float = 1.08f,
)

// Modifier extension — fun not @Composable
fun Modifier.{p}PulseEffect(
    trigger: Int,
    config: {P}PulseConfig = {P}PulseConfig(),
): Modifier = composed {                           // 'composed' for stateful Modifier
    val scale = remember { Animatable(1f) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            scale.animateTo(
                targetValue = config.scaleMax,
                animationSpec = tween(config.durationMillis / 2, easing = {P}PrimitiveMotion.EaseDecelerate)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(config.durationMillis / 2, easing = {P}PrimitiveMotion.EaseAccelerate)
            )
        }
    }

    graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}
```

**Key rules**:
- Extension name: `{p}` (lowercase prefix) + camelCase verb + `Effect` suffix
- `composed {}` (not `@Composable`) for `Modifier` that needs `remember`/`LaunchedEffect`
- `drawWithContent` for canvas-level effects (glitch, shimmer); `graphicsLayer` for transform effects (shake, pulse)
- Never hardcode duration Int — use `{P}PrimitiveMotion.*` constants

---

## Dialog Component

Wraps a dialog scaffold. Content state is `@Immutable data class` with `companion object { val sample = ... }`. Body composable split from wrapper.

```kotlin
// Content state — @Immutable, companion sample for previews
@Immutable
data class {P}ConfirmDialogContent(
    val title: String,
    val message: String,
    val confirmText: String = "Confirm",
    val cancelText: String = "Cancel",
    val confirmColor: Color = {P}PrimitiveColors.Blue500,
) {
    companion object {
        val sample = {P}ConfirmDialogContent(
            title = "Are you sure?",
            message = "This action cannot be undone."
        )
    }
}

// Wrapper — nullable content drives show/hide via DialogScaffold
@Composable
fun {P}ConfirmDialog(
    content: {P}ConfirmDialogContent?,   // null = hidden
    hazeState: HazeState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    DialogScaffold(
        content = content,
        hazeState = hazeState,
        onBackdropClick = onDismiss
    ) { safeContent ->
        {P}ConfirmDialogBody(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding({P}PrimitiveSpacing.Md)
                .clickable { },             // consume clicks — prevent backdrop dismiss
            content = safeContent,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
        )
    }
}

// Body — pure display, testable without DialogScaffold
@Composable
fun {P}ConfirmDialogBody(
    modifier: Modifier,
    content: {P}ConfirmDialogContent,
    onConfirm: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    // Outer gradient box + inner white card + header + content + action buttons
}
```

**Key rules**:
- Always split into `{P}XxxDialog` (wrapper with scaffold) and `{P}XxxDialogBody` (pure composable)
- Use detected button component for primary CTA; use `content.buttonColor` not hardcoded Color
- `HazeState` from parent, not `rememberHazeState()` inside dialog
