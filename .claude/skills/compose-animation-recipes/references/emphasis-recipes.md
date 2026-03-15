# Emphasis Recipes

All specs from `com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets`.
Use Phase 1 Qzds effects directly — do not re-implement their logic.

---

## 1. Shake for Errors
**Use when:** wrong answer selected, form validation fails, invalid input.
Uses `QzdsShakeEffect` from Phase 1.

```kotlin
var shakeTrigger by remember { mutableIntStateOf(0) }

AnswerButton(
    modifier = Modifier.qzdsShake(
        trigger = shakeTrigger,
        config = QzdsShakeConfig(intensity = 8.dp),  // default spec = WrongAnswerShake
    ),
    onClick = {
        if (isWrong) shakeTrigger++
    }
)
```

---

## 2. Pulse for Attention
**Use when:** active lifeline needs highlighting, timer is low, call-to-action needs emphasis.
Uses `QzdsPulseEffect` from Phase 1.

```kotlin
LifelineButton(
    modifier = Modifier.qzdsPulse(
        enabled = isTimerLow,   // stops automatically when false
        config = QzdsPulseConfig(
            scaleRange = 0.06f,
            alphaRange = 0.25f,
        ),
    )
)
```

---

## 3. Spotlight Highlight
**Use when:** tutorial step focuses on a UI element, hint system draws eye to an option.
Uses `QzdsSpotlightEffect` from Phase 1.

```kotlin
Box(
    modifier = Modifier
        .fillMaxSize()
        .qzdsSpotlight(
            radius = 80.dp,
            enabled = isTutorialActive,  // false = full dim overlay
        )
) {
    ScreenContent()
}
```

---

## 4. Shimmer for Loading
**Use when:** content is loading, skeleton placeholder, async data pending.
Uses `QzdsShimmerEffect` from Phase 1.

```kotlin
Box(
    modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(QzdsTheme.colorScheme.surfaceVariant)
        .qzdsShimmer(enabled = isLoading)
)
```

---

## 5. Color Flash Feedback
**Use when:** correct answer confirmed, points awarded, button tap acknowledgement.

```kotlin
val flashColor by animateColorAsState(
    targetValue = if (isCorrect) QzdsTheme.colorScheme.correct else Color.Transparent,
    animationSpec = QzdsMotionPresets.Smooth,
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
        scale.animateTo(1.2f, animationSpec = QzdsMotionPresets.Snappy)
        scale.animateTo(1f, animationSpec = QzdsMotionPresets.Gentle)
    }
}

ScoreBadge(modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value })
```
