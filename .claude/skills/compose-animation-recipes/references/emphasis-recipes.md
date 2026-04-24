# Emphasis Recipes

`{MP}` = detected MotionPresets, `{P}` = component prefix, `{p}` = lowercase prefix.
Use existing effects directly — do not re-implement their logic.

---

## 1. Shake for Errors
**Use when:** wrong answer selected, form validation fails, invalid input.

```kotlin
var shakeTrigger by remember { mutableIntStateOf(0) }

Button(
    modifier = Modifier.{p}Shake(
        trigger = shakeTrigger,
        config = {P}ShakeConfig(intensity = 8.dp),
    ),
    onClick = {
        if (isWrong) shakeTrigger++
    }
)
```

---

## 2. Pulse for Attention
**Use when:** element needs highlighting, timer is low, call-to-action needs emphasis.

```kotlin
ActionButton(
    modifier = Modifier.{p}Pulse(
        enabled = isTimerLow,
        config = {P}PulseConfig(
            scaleRange = 0.06f,
            alphaRange = 0.25f,
        ),
    )
)
```

---

## 3. Spotlight Highlight
**Use when:** tutorial step focuses on a UI element, hint system draws eye to an option.

```kotlin
Box(
    modifier = Modifier
        .fillMaxSize()
        .{p}Spotlight(
            radius = 80.dp,
            enabled = isTutorialActive,
        )
) {
    ScreenContent()
}
```

---

## 4. Shimmer for Loading
**Use when:** content is loading, skeleton placeholder, async data pending.

```kotlin
Box(
    modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .clip(RoundedCornerShape(12.dp))
        .{p}Shimmer(enabled = isLoading)
)
```

---

## 5. Color Flash Feedback
**Use when:** correct answer confirmed, points awarded, button tap acknowledgement.

```kotlin
val flashColor by animateColorAsState(
    targetValue = if (isCorrect) successColor else Color.Transparent,
    animationSpec = {MP}.Smooth,
    label = "feedbackFlash",
)

Box(
    modifier = Modifier
        .background(flashColor)
        .padding(16.dp)
) { content() }
```

---

## 6. Scale Pop (single-shot feedback)
**Use when:** score increments, badge unlocked, quick positive confirmation.

```kotlin
var popTrigger by remember { mutableIntStateOf(0) }
val scale = remember { Animatable(1f) }

LaunchedEffect(popTrigger) {
    if (popTrigger > 0) {
        scale.animateTo(1.2f, animationSpec = {MP}.Snappy)
        scale.animateTo(1f, animationSpec = {MP}.Gentle)
    }
}

ScoreBadge(modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value })
```
