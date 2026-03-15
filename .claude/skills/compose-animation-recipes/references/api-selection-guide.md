# API Selection Guide

## Decision Tree

```
Need to animate...
│
├─ Visibility of a composable?
│   ├─ Simple show/hide, same content → AnimatedVisibility
│   └─ Different content per state    → AnimatedContent (with key)
│
├─ A single value driven by state?
│   ├─ Float   → animateFloatAsState(targetValue, spec)
│   ├─ Color   → animateColorAsState(targetValue, spec)
│   ├─ Dp      → animateDpAsState(targetValue, spec)
│   └─ Size/Offset → animateSizeAsState / animateOffsetAsState
│
├─ Multiple values changing together?
│   └─ updateTransition → animate* extensions inside lambda
│
├─ Precise coroutine control (sequence, await, cancel)?
│   └─ Animatable + LaunchedEffect(trigger) { animatable.animateTo(...) }
│
├─ Infinite loop?
│   └─ rememberInfiniteTransition (guard with `if (!enabled) return@composed this`)
│
└─ Already covered by a Qzds effect?
    └─ Use it — see effect-catalog.md
```

## AnimationSpec Selection

### spring() — use for interactive, physics-based feel
```kotlin
// Bouncy (low damping) — victory, celebration
animationSpec = QzdsMotionPresets.Bouncy

// Snappy (medium damping, high stiffness) — button tap, quick feedback
animationSpec = QzdsMotionPresets.Snappy

// Gentle (high damping) — dialogs, content panels
animationSpec = QzdsMotionPresets.Gentle
```
Spring has no fixed duration — it settles naturally. Avoid spring for choreographed sequences.

### tween() — use for predictable, time-based transitions
```kotlin
// Quick exit (100ms)
animationSpec = QzdsMotionPresets.Quick

// Standard state change (200ms)
animationSpec = QzdsMotionPresets.Smooth

// Intentional entrance (300ms)
animationSpec = QzdsMotionPresets.Dramatic
```

### keyframes() — use for multi-step choreography
```kotlin
// Pattern from QzdsMotionPresets.WrongAnswerShake:
animationSpec = keyframes {
    durationMillis = QzdsPrimitiveMotion.Emphasis // 400ms
    0f at 0
    -1f at QzdsPrimitiveMotion.Emphasis / 6
    1f at QzdsPrimitiveMotion.Emphasis / 3
    0f at QzdsPrimitiveMotion.Emphasis
}
```

## Performance Considerations

- `rememberInfiniteTransition` keeps running even when composable is off-screen.
  Always guard: `if (!enabled) return@composed this`
- `Animatable` inside `composed {}` — use `remember { Animatable(0f) }` to survive recomposition
- `drawWithContent` / `drawWithCache` — prefer over `graphicsLayer` for draw-only effects
- `graphicsLayer { }` — use for transform (scale, rotation, translation, alpha) without recomposition
- Avoid creating `Animatable` inside lambdas that recompose frequently

## Common Mistakes

| Mistake | Fix |
|---------|-----|
| `spring(dampingRatio = 0.4f)` | `QzdsMotionPresets.Bouncy` |
| `tween(durationMillis = 300)` | `QzdsMotionPresets.Dramatic` |
| `tween(300)` in infinite loop | Add `enabled` guard, stop when invisible |
| Animating inside `items {}` without key | Add `key = { item.id }` to LazyColumn |
| `AnimatedVisibility` without enter/exit | Always specify `enter` + `exit` params |
| `rememberInfiniteTransition` in loop | Guard with `if (!enabled) return@composed this` |
| Missing `label` in `animate*` | Add `label = "myAnimation"` for tooling |

## AnimatedVisibility Quick Setup
```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn(QzdsMotionPresets.Smooth) + slideInVertically(
        animationSpec = QzdsMotionPresets.Gentle,
        initialOffsetY = { it / 4 }
    ),
    exit = fadeOut(QzdsMotionPresets.Quick) + slideOutVertically(
        animationSpec = QzdsMotionPresets.Quick,
        targetOffsetY = { it / 4 }
    ),
) { content() }
```

## AnimatedContent Quick Setup
```kotlin
AnimatedContent(
    targetState = currentState,
    transitionSpec = {
        (fadeIn(QzdsMotionPresets.Smooth) + scaleIn(initialScale = 0.92f, animationSpec = QzdsMotionPresets.Gentle))
            .togetherWith(fadeOut(QzdsMotionPresets.Quick) + scaleOut(targetScale = 0.92f))
    },
    label = "contentTransition",
) { state -> RenderFor(state) }
```
