# Effect Catalog

Discover existing effects before writing custom animation code.

## Discovery

```
Glob: **/effect/*.kt                     → effect files
Glob: **/effect/motion/*.kt              → motion preset files
Grep: "fun Modifier\." in **/effect/*.kt → modifier extensions
Grep: "^fun {P}" in **/effect/*.kt       → composable effects
```

## Quick Reference Table

Scan effect files and populate this table at runtime. Common patterns:

| Effect | API Pattern | Config class | Use when |
|--------|------------|-------------|---------|
| Shake | `Modifier.{p}Shake(trigger, config)` | `{P}ShakeConfig` | Wrong answer, validation error |
| Pulse | `Modifier.{p}Pulse(enabled, config)` | `{P}PulseConfig` | Draw attention, timer warning |
| Shimmer | `Modifier.{p}Shimmer(enabled)` | — | Loading skeleton, pending state |
| Spotlight | `Modifier.{p}Spotlight(radius, enabled)` | — | Highlight element, tutorial focus |
| Confetti | `{P}ConfettiOverlay(trigger, modifier, config)` | `{P}ConfettiConfig` | Victory, celebration |
| Text Reveal | `{P}TextReveal(text, trigger, style, delayPerChar)` | — | Question text animation |
| Glitch | `Modifier.{p}GlitchEffect(trigger, config)` | `{P}GlitchConfig` | Cyberpunk vibe, error variant |

---

## Signature Patterns

### Shake Effect
```kotlin
Modifier.{p}Shake(
    trigger: Int,                          // increment to re-trigger
    config: {P}ShakeConfig = {P}ShakeConfig(
        intensity: Dp = 8.dp,
        spec: AnimationSpec<Float> = {MP}.WrongAnswerShake,
    )
)
```

### Pulse Effect
```kotlin
Modifier.{p}Pulse(
    enabled: Boolean,
    config: {P}PulseConfig = {P}PulseConfig(
        scaleRange: Float = 0.05f,
        alphaRange: Float = 0.3f,
    )
)
```

### Shimmer Effect
```kotlin
Modifier.{p}Shimmer(enabled: Boolean)
```

### Spotlight Effect
```kotlin
Modifier.{p}Spotlight(
    radius: Dp,
    enabled: Boolean,
)
```

### Confetti Effect
```kotlin
{P}ConfettiOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
    config: {P}ConfettiConfig = {P}ConfettiConfig(
        particleCount: Int = 50,
        durationMs: Int = {PM}.VERY_SLOW,
    )
)
```

### Text Reveal
```kotlin
{P}TextReveal(
    text: String,
    trigger: Int,
    style: TextStyle,
    delayPerChar: Int = 30,
)
```

### Glitch Effect
```kotlin
Modifier.{p}GlitchEffect(
    trigger: Int,
    config: {P}GlitchConfig = {P}GlitchConfig(
        slices: Int = 20,
        durationMillis: Int = 500,
    )
)
```

**Note:** Actual function names, config classes, and defaults vary by project. Always read the actual `.kt` files to confirm signatures.
