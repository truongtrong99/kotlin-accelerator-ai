# Transition Recipes

All specs from `com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets`.
All durations from `com.creative.aiquiz.theme.QzdsPrimitiveMotion`.

---

## 1. Cross-Fade Between States
**Use when:** same slot shows different content (loading → data, question → answer).

```kotlin
AnimatedContent(
    targetState = uiState,
    transitionSpec = {
        fadeIn(animationSpec = QzdsMotionPresets.Smooth)
            .togetherWith(fadeOut(animationSpec = QzdsMotionPresets.Quick))
    },
    label = "stateCrossFade",
) { state ->
    when (state) {
        is Loading -> LoadingView()
        is Ready   -> ContentView(state.data)
    }
}
```

---

## 2. Slide Left / Right (page turn)
**Use when:** quiz question advances forward/backward, tab content switches.

```kotlin
AnimatedContent(
    targetState = questionIndex,
    transitionSpec = {
        val toRight = targetState > initialState
        (slideInHorizontally(
            animationSpec = QzdsMotionPresets.Gentle,
            initialOffsetX = { if (toRight) it else -it },
        ) + fadeIn(QzdsMotionPresets.Smooth))
            .togetherWith(
                slideOutHorizontally(
                    animationSpec = QzdsMotionPresets.Quick,
                    targetOffsetX = { if (toRight) -it else it },
                ) + fadeOut(QzdsMotionPresets.Quick)
            )
    },
    label = "questionSlide",
) { index -> QuestionView(index) }
```

---

## 3. AnimatedContent with SizeTransform
**Use when:** content changes size as well as appearance (collapsing card, expanding panel).

```kotlin
AnimatedContent(
    targetState = isExpanded,
    transitionSpec = {
        (fadeIn(QzdsMotionPresets.Smooth) + expandVertically(animationSpec = QzdsMotionPresets.Gentle))
            .togetherWith(fadeOut(QzdsMotionPresets.Quick) + shrinkVertically(QzdsMotionPresets.Quick))
            .using(SizeTransform(clip = false))
    },
    label = "expandCollapse",
) { expanded ->
    if (expanded) ExpandedContent() else CollapsedContent()
}
```

---

## 4. Scale + Fade Content Swap
**Use when:** dialog content changes (step 1 → step 2 wizard), overlay state transitions.

```kotlin
AnimatedContent(
    targetState = dialogStep,
    transitionSpec = {
        (scaleIn(initialScale = 0.92f, animationSpec = QzdsMotionPresets.Gentle) +
         fadeIn(QzdsMotionPresets.Smooth))
            .togetherWith(
                scaleOut(targetScale = 0.92f, animationSpec = QzdsMotionPresets.Quick) +
                fadeOut(QzdsMotionPresets.Quick)
            )
    },
    label = "dialogStepTransition",
) { step -> DialogStepContent(step) }
```

---

## 5. Shared Element Transition Setup
**Use when:** element visually travels between two screens (card → detail, thumbnail → full).
Requires `ExperimentalSharedTransitionApi` (Compose 1.7+).

```kotlin
// In the source composable:
SharedTransitionLayout {
    AnimatedContent(targetState = showDetail) { isDetail ->
        if (!isDetail) {
            Image(
                modifier = Modifier.sharedElement(
                    state = rememberSharedContentState(key = "hero-image"),
                    animatedVisibilityScope = this@AnimatedContent,
                    boundsTransform = { _, _ ->
                        spring(animationSpec = QzdsMotionPresets.Gentle)
                    },
                )
            )
        } else {
            DetailScreen(
                imageModifier = Modifier.sharedElement(
                    state = rememberSharedContentState(key = "hero-image"),
                    animatedVisibilityScope = this@AnimatedContent,
                )
            )
        }
    }
}
```

---

## 6. updateTransition (multiple properties)
**Use when:** several visual properties change together on the same state (color + elevation + scale).

```kotlin
val transition = updateTransition(targetState = isSelected, label = "selectionTransition")

val scale by transition.animateFloat(
    transitionSpec = { QzdsMotionPresets.Snappy },
    label = "scale",
) { selected -> if (selected) 1.05f else 1f }

val elevation by transition.animateDp(
    transitionSpec = { QzdsMotionPresets.Smooth },
    label = "elevation",
) { selected -> if (selected) 8.dp else 2.dp }

val borderColor by transition.animateColor(
    transitionSpec = { QzdsMotionPresets.Smooth },
    label = "borderColor",
) { selected -> if (selected) QzdsTheme.colorScheme.primary else Color.Transparent }
```
