# Celebration Recipes

`{MP}` = detected MotionPresets, `{PM}` = detected PrimitiveMotion, `{P}` = component prefix, `{p}` = lowercase prefix.
Use existing effects directly — do not re-implement their logic.

---

## 1. Confetti Burst
**Use when:** game victory, correct final answer, achievement unlocked.
Check if project has a ConfettiOverlay composable.

```kotlin
Box(modifier = Modifier.fillMaxSize()) {
    GameContent()
    {P}ConfettiOverlay(
        trigger = victoryTrigger,
        config = {P}ConfettiConfig(
            particleCount = 80,
            durationMs = {PM}.VERY_SLOW,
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
            animationSpec = {MP}.VictoryBounce,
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
Check if project has a haptics controller composable.

```kotlin
val haptics = rememberHaptics()  // detect actual function name from codebase
val scale = remember { Animatable(1f) }

LaunchedEffect(isCorrect) {
    if (isCorrect) {
        haptics.success()
        scale.animateTo(1.25f, animationSpec = {MP}.Snappy)
        scale.animateTo(1f, animationSpec = {MP}.Gentle)
    }
}

Button(
    modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value }
)
```

---

## 4. Glitch Celebration (cyberpunk variant)
**Use when:** unexpected win, high-tension moment, dramatic reveal.
Check if project has a GlitchEffect modifier.

```kotlin
var glitchTrigger by remember { mutableIntStateOf(0) }

LaunchedEffect(isVictory) {
    if (isVictory) glitchTrigger++
}

Text(
    text = "CORRECT!",
    modifier = Modifier.{p}GlitchEffect(
        trigger = glitchTrigger,
        config = {P}GlitchConfig(
            slices = 25,
            durationMillis = {PM}.SLOW,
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
        delay({PM}.MEDIUM.toLong())
        showScore = true
        delay({PM}.LONG.toLong())
        confettiTrigger++
    }
}
```
