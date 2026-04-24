# Entrance Recipes

`{MP}` = detected MotionPresets, `{PM}` = detected PrimitiveMotion, `{P}` = component prefix.

---

## 1. Fade + Slide Up (standard entrance)
**Use when:** dialog opens, card appears, bottom sheet enters.

```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn(animationSpec = {MP}.Smooth) +
            slideInVertically(
                animationSpec = {MP}.Gentle,
                initialOffsetY = { it / 4 },
            ),
    exit = fadeOut(animationSpec = {MP}.Quick) +
           slideOutVertically(
               animationSpec = {MP}.Quick,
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
        animationSpec = {MP}.Bouncy,
    ) + fadeIn(animationSpec = {MP}.Smooth),
    exit = scaleOut(
        targetScale = 0.85f,
        animationSpec = {MP}.Quick,
    ) + fadeOut(animationSpec = {MP}.Quick),
) { content() }
```

---

## 3. Staggered List Entrance
**Use when:** list items load sequentially, rows appear one-by-one.

```kotlin
items.forEachIndexed { index, item ->
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 60L)  // 60ms stagger between items
        visible.value = true
    }
    AnimatedVisibility(
        visible = visible.value,
        enter = fadeIn(animationSpec = {MP}.Smooth) +
                slideInHorizontally(
                    animationSpec = {MP}.Gentle,
                    initialOffsetX = { -it / 3 },
                ),
    ) { ItemComposable(item) }
}
```

---

## 4. Text Reveal (character-by-character)
**Use when:** text appears progressively, hint is revealed.
Check if project has a TextReveal effect — use it directly, don't re-implement.

```kotlin
// If project has {P}TextReveal:
{P}TextReveal(
    text = questionText,
    trigger = revealTrigger,
    style = {P}Theme.typography.body1,
    delayPerChar = 30,
)
```

---

## 5. Slide In from Edge (page-level)
**Use when:** screen enters from right during navigation, panel slides in from bottom.

```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = slideInHorizontally(
        animationSpec = {MP}.Gentle,
        initialOffsetX = { it },    // from right; use { -it } for left
    ) + fadeIn(animationSpec = {MP}.Smooth),
    exit = slideOutHorizontally(
        animationSpec = {MP}.Quick,
        targetOffsetX = { -it / 2 },
    ) + fadeOut(animationSpec = {MP}.Quick),
) { content() }
```
