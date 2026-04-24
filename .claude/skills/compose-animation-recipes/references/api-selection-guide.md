# API Selection Guide

`{MP}` = detected MotionPresets object, `{PM}` = detected PrimitiveMotion object.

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
└─ Already covered by an existing effect?
    └─ Use it — see effect-catalog.md
```

## AnimationSpec Selection

### spring() — interactive, physics-based feel
```kotlin
// Bouncy (low damping) — victory, celebration
animationSpec = {MP}.Bouncy

// Snappy (medium damping, high stiffness) — button tap, quick feedback
animationSpec = {MP}.Snappy

// Gentle (high damping) — dialogs, content panels
animationSpec = {MP}.Gentle
```
Spring has no fixed duration — it settles naturally. Avoid spring for choreographed sequences.

### tween() — predictable, time-based transitions
```kotlin
// Quick exit
animationSpec = {MP}.Quick

// Standard state change
animationSpec = {MP}.Smooth

// Intentional entrance
animationSpec = {MP}.Dramatic
```

### keyframes() — multi-step choreography
```kotlin
animationSpec = keyframes {
    durationMillis = {PM}.EMPHASIS  // 400ms
    0f at 0
    -1f at {PM}.EMPHASIS / 6
    1f at {PM}.EMPHASIS / 3
    0f at {PM}.EMPHASIS
}
```

## Performance Considerations

- `rememberInfiniteTransition` keeps running even when composable is off-screen. Always guard: `if (!enabled) return@composed this`
- `Animatable` inside `composed {}` — use `remember { Animatable(0f) }` to survive recomposition
- `drawWithContent` / `drawWithCache` — prefer over `graphicsLayer` for draw-only effects
- `graphicsLayer { }` — use for transform (scale, rotation, translation, alpha) without recomposition
- Avoid creating `Animatable` inside lambdas that recompose frequently

## Common Mistakes

| Mistake | Fix |
|---------|-----|
| `spring(dampingRatio = 0.4f)` | `{MP}.Bouncy` |
| `tween(durationMillis = 300)` | `{MP}.Dramatic` |
| `tween(300)` in infinite loop | Add `enabled` guard, stop when invisible |
| Animating inside `items {}` without key | Add `key = { item.id }` to LazyColumn |
| `AnimatedVisibility` without enter/exit | Always specify `enter` + `exit` params |
| Missing `label` in `animate*` | Add `label = "myAnimation"` for tooling |

## AnimatedVisibility Quick Setup
```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn({MP}.Smooth) + slideInVertically(
        animationSpec = {MP}.Gentle,
        initialOffsetY = { it / 4 }
    ),
    exit = fadeOut({MP}.Quick) + slideOutVertically(
        animationSpec = {MP}.Quick,
        targetOffsetY = { it / 4 }
    ),
) { content() }
```

## AnimatedContent Quick Setup
```kotlin
AnimatedContent(
    targetState = currentState,
    transitionSpec = {
        (fadeIn({MP}.Smooth) + scaleIn(initialScale = 0.92f, animationSpec = {MP}.Gentle))
            .togetherWith(fadeOut({MP}.Quick) + scaleOut(targetScale = 0.92f))
    },
    label = "contentTransition",
) { state -> RenderFor(state) }
```
