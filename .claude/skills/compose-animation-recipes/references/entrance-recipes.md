# Entrance Recipes

All specs from `com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets`.
All durations from `com.creative.aiquiz.theme.QzdsPrimitiveMotion`.

---

## 1. Fade + Slide Up (standard entrance)
**Use when:** dialog opens, card appears, bottom sheet enters.

```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn(animationSpec = QzdsMotionPresets.Smooth) +
            slideInVertically(
                animationSpec = QzdsMotionPresets.Gentle,
                initialOffsetY = { it / 4 },
            ),
    exit = fadeOut(animationSpec = QzdsMotionPresets.Quick) +
           slideOutVertically(
               animationSpec = QzdsMotionPresets.Quick,
               targetOffsetY = { it / 4 },
           ),
) { content() }
```

---

## 2. Scale + Fade In (pop-in)
**Use when:** answer option appears, score badge enters, chip reveals.

```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = scaleIn(
        initialScale = 0.85f,
        animationSpec = QzdsMotionPresets.Bouncy,
    ) + fadeIn(animationSpec = QzdsMotionPresets.Smooth),
    exit = scaleOut(
        targetScale = 0.85f,
        animationSpec = QzdsMotionPresets.Quick,
    ) + fadeOut(animationSpec = QzdsMotionPresets.Quick),
) { content() }
```

---

## 3. Staggered List Entrance
**Use when:** answer options load sequentially, leaderboard rows appear one-by-one.

```kotlin
items.forEachIndexed { index, item ->
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 60L)  // 60ms stagger between items
        visible.value = true
    }
    AnimatedVisibility(
        visible = visible.value,
        enter = fadeIn(animationSpec = QzdsMotionPresets.Smooth) +
                slideInHorizontally(
                    animationSpec = QzdsMotionPresets.Gentle,
                    initialOffsetX = { -it / 3 },
                ),
    ) { ItemComposable(item) }
}
```

---

## 4. Text Reveal (character-by-character)
**Use when:** question text appears, AI hint is revealed, result message animates in.
Uses `QzdsTextReveal` from Phase 1 — do not re-implement.

```kotlin
// trigger = 0 → hidden, trigger > 0 → reveal
QzdsTextReveal(
    text = questionText,
    trigger = revealTrigger,        // increment to replay
    style = QzdsTheme.typography.bodyLarge,
    delayPerChar = 30,              // ms per character (default)
)
```

---

## 5. Slide In from Edge (page-level)
**Use when:** screen enters from the right during navigation, panel slides in from bottom.

```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = slideInHorizontally(
        animationSpec = QzdsMotionPresets.Gentle,
        initialOffsetX = { it },    // from right; use { -it } for left
    ) + fadeIn(animationSpec = QzdsMotionPresets.Smooth),
    exit = slideOutHorizontally(
        animationSpec = QzdsMotionPresets.Quick,
        targetOffsetX = { -it / 2 },
    ) + fadeOut(animationSpec = QzdsMotionPresets.Quick),
) { content() }
```
