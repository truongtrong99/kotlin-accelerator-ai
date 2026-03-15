# Effect Catalog — Phase 1 Qzds Effects

All effects live in `com.creative.aiquiz.ui.component.effect`.
All motion specs in `com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets`.

## Quick Reference Table

| Effect | File | API | Config class | Use when |
|--------|------|-----|-------------|---------|
| Shake | `QzdsShakeEffect.kt` | `Modifier.qzdsShake(trigger, config)` | `QzdsShakeConfig` | Wrong answer, validation error |
| Pulse | `QzdsPulseEffect.kt` | `Modifier.qzdsPulse(enabled, config)` | `QzdsPulseConfig` | Draw attention, active lifeline, timer warning |
| Shimmer | `QzdsShimmerEffect.kt` | `Modifier.qzdsShimmer(enabled)` | — (no config) | Loading skeleton, pending state |
| Spotlight | `QzdsSpotlightEffect.kt` | `Modifier.qzdsSpotlight(radius, enabled)` | — (params only) | Highlight active element, tutorial focus |
| Confetti | `QzdsConfettiEffect.kt` | `QzdsConfettiOverlay(trigger, modifier, config)` | `QzdsConfettiConfig` | Victory, correct answer celebration |
| Text Reveal | `QzdsRevealEffect.kt` | `QzdsTextReveal(text, trigger, style, delayPerChar)` | — (params only) | Question text animation, AI hint reveal |
| Haptics | `QzdsHaptics.kt` | `rememberQzdsHaptics()` → controller | `QzdsHapticsController` | Tactile feedback on any interaction |
| Glitch | `QzdsGlitchEffect.kt` | `Modifier.qzdsGlitchEffect(trigger, config)` | `QzdsGlitchConfig` | Cyberpunk/tech vibe, wrong answer variant |

---

## Detailed Signatures

### QzdsShakeEffect
```kotlin
// Modifier extension — trigger increments on each shake
Modifier.qzdsShake(
    trigger: Int,                          // increment to re-trigger
    config: QzdsShakeConfig = QzdsShakeConfig(
        intensity: Dp = 8.dp,
        spec: AnimationSpec<Float> = QzdsMotionPresets.WrongAnswerShake,
    )
)
```

### QzdsPulseEffect
```kotlin
// Modifier extension — loops while enabled = true
Modifier.qzdsPulse(
    enabled: Boolean,
    config: QzdsPulseConfig = QzdsPulseConfig(
        scaleRange: Float = 0.05f,   // max scale delta from 1f
        alphaRange: Float = 0.3f,    // max alpha reduction from 1f
    )
)
```

### QzdsShimmerEffect
```kotlin
// Modifier extension — no config, loops while enabled = true
Modifier.qzdsShimmer(enabled: Boolean)
```

### QzdsSpotlightEffect
```kotlin
// Modifier extension — animates radius 0.dp → radius when enabled
Modifier.qzdsSpotlight(
    radius: Dp,           // spotlight circle radius
    enabled: Boolean,     // false = full dim overlay
)
```

### QzdsConfettiEffect
```kotlin
// Composable overlay — place in Box over content
QzdsConfettiOverlay(
    trigger: Int,                              // increment to re-trigger
    modifier: Modifier = Modifier,
    config: QzdsConfettiConfig = QzdsConfettiConfig(
        particleCount: Int = 50,
        colors: List<Color> = listOf(...),     // 6 default colors
        durationMs: Int = QzdsPrimitiveMotion.VerySlow,  // 1200ms
    )
)
```

### QzdsRevealEffect
```kotlin
// Composable — animates character-by-character text reveal
QzdsTextReveal(
    text: String,
    trigger: Int,                   // increment to re-trigger
    style: TextStyle,
    delayPerChar: Int = 30,         // ms per character
)
```

### QzdsHaptics
```kotlin
// Obtain controller in composable scope
val haptics = rememberQzdsHaptics()
// Then call imperatively:
haptics.success()  // HapticFeedbackType.Confirm
haptics.error()    // HapticFeedbackType.Reject
haptics.tick()     // HapticFeedbackType.TextHandleMove
```

### QzdsGlitchEffect
```kotlin
// Modifier extension — trigger increments to re-trigger
Modifier.qzdsGlitchEffect(
    trigger: Int,
    config: QzdsGlitchConfig = QzdsGlitchConfig(
        slices: Int = 20,
        durationMillis: Int = 500,
        glitchColors: List<Color> = listOf(Cyan, Magenta, Yellow, ...),
        maxTranslation: Float = 20f,
        maxScale: Float = 0.3f,
    )
)
```
