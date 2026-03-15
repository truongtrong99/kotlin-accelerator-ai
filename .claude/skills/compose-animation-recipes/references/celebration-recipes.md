# Celebration Recipes

All specs from `com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets`.
Use Phase 1 Qzds effects directly — do not re-implement their logic.

---

## 1. Confetti Burst
**Use when:** game victory, correct final answer, achievement unlocked.
Uses `QzdsConfettiOverlay` from Phase 1.

```kotlin
Box(modifier = Modifier.fillMaxSize()) {
    GameContent()
    QzdsConfettiOverlay(
        trigger = victoryTrigger,     // increment to fire
        config = QzdsConfettiConfig(
            particleCount = 80,
            durationMs = QzdsPrimitiveMotion.VerySlow,  // 1200ms
        ),
    )
}
```

---

## 2. Spring Bounce Victory
**Use when:** victory amount scales into view, win banner pops in, prize revealed.

```kotlin
val scale = remember { Animatable(0f) }

LaunchedEffect(isVictory) {
    if (isVictory) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = QzdsMotionPresets.VictoryBounce,
        )
    }
}

VictoryPanel(
    modifier = Modifier.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        alpha = scale.value.coerceIn(0f, 1f)
    }
)
```

---

## 3. Scale Pop + Haptic
**Use when:** correct answer tap, lifeline activated, bonus points earned.
Combines `Animatable` scale with `rememberQzdsHaptics()` from Phase 1.

```kotlin
val haptics = rememberQzdsHaptics()
val scale = remember { Animatable(1f) }

LaunchedEffect(isCorrect) {
    if (isCorrect) {
        haptics.success()
        scale.animateTo(1.25f, animationSpec = QzdsMotionPresets.Snappy)
        scale.animateTo(1f, animationSpec = QzdsMotionPresets.Gentle)
    }
}

AnswerButton(
    modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value }
)
```

---

## 4. Glitch Celebration (cyberpunk variant)
**Use when:** unexpected win, high-tension correct answer, dramatic reveal moment.
Uses `QzdsGlitchEffect` from Phase 1.

```kotlin
var glitchTrigger by remember { mutableIntStateOf(0) }

LaunchedEffect(isVictory) {
    if (isVictory) glitchTrigger++
}

Text(
    text = "CORRECT!",
    style = QzdsTheme.typography.displayLarge,
    modifier = Modifier.qzdsGlitchEffect(
        trigger = glitchTrigger,
        config = QzdsGlitchConfig(
            slices = 25,
            durationMillis = QzdsPrimitiveMotion.Slow,  // 500ms
        ),
    ),
)
```

---

## 5. Staggered Celebration Sequence
**Use when:** victory screen needs multi-step choreography (banner → score → confetti).

```kotlin
var showBanner by remember { mutableStateOf(false) }
var showScore by remember { mutableStateOf(false) }
var confettiTrigger by remember { mutableIntStateOf(0) }

LaunchedEffect(isVictory) {
    if (isVictory) {
        showBanner = true
        delay(QzdsPrimitiveMotion.Medium.toLong())  // 200ms
        showScore = true
        delay(QzdsPrimitiveMotion.Long.toLong())    // 300ms
        confettiTrigger++
    }
}
```
