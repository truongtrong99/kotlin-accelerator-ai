---
name: compose-animation-recipes
description: Animation recipe book + code generator for Compose. Given a description of desired animation behavior, selects the right API, uses QzdsMotionPresets, and generates ready-to-use code. Use when adding any animation, transition, or motion effect to the quiz app.
trigger: /animate
---

# Compose Animation Recipes

Generate production-ready animation code using the project's motion system.

## When to Use

- Adding entrance/exit animation to any composable
- Making UI elements draw attention (error feedback, loading states)
- Celebration moments (correct answer, victory, achievements)
- Navigating between content states (tabs, pages, dialogs)
- Any "how do I animate X?" question in this codebase

## Workflow

### Step 1 — Parse the Description
Identify what kind of motion is needed:
- What triggers it? (state change, user action, timer, loop)
- What properties change? (position, scale, alpha, color)
- One-shot or continuous?
- Does a Phase 1 Qzds effect already cover it?

### Step 2 — Check Phase 1 Effects First
Before writing any animation, check `references/effect-catalog.md` for existing Qzds effects.
If an effect matches, use it directly — don't regenerate.

### Step 3 — Categorize
| Category | Triggers |
|----------|---------|
| **entrance** | item appears, screen loads, dialog opens |
| **exit** | item disappears, dialog closes |
| **emphasis** | error, attention, loading, highlight |
| **transition** | state change, tab switch, page turn |
| **celebration** | correct answer, victory, achievement |
| **suspense** | timer, countdown, tension |

### Step 4 — API Selection Decision Tree

```
Animating visibility of a composable?
  └─ With enter/exit content? → AnimatedContent
  └─ Simple show/hide?        → AnimatedVisibility

Animating a single value tied to state?
  └─ Float/Color/Dp/Size     → animateXAsState(spec = QzdsMotionPresets.*)

Need precise multi-step control?
  └─ Coroutine-driven sequence → Animatable + LaunchedEffect

Infinite loop?
  └─ rememberInfiniteTransition (only when visible — use `enabled` guard)

Physics feel (bouncy)?
  └─ spring() spec → use QzdsMotionPresets.Bouncy / Snappy / Gentle

Time-based sequence?
  └─ keyframes() spec → QzdsMotionPresets.WrongAnswerShake pattern

Multiple properties animating together?
  └─ updateTransition → animate* inside transition block

Already have a Qzds effect?
  └─ Use Modifier.qzdsShake / qzdsPulse / qzdsShimmer / qzdsSpotlight
  └─ Or: QzdsConfettiOverlay / QzdsTextReveal / Modifier.qzdsGlitchEffect
```

### Step 5 — Select Recipe + Generate Code
Load the relevant recipe file, select the matching pattern, adapt to context:
- `references/entrance-recipes.md` — fade, scale, slide, stagger, reveal
- `references/emphasis-recipes.md` — shake, pulse, shimmer, spotlight, color flash
- `references/celebration-recipes.md` — confetti, bounce, pop+haptic, glitch
- `references/transition-recipes.md` — crossfade, slide, AnimatedContent, shared element

### Step 6 — Apply Project Rules
- Always use `QzdsMotionPresets.*` specs — never raw `spring(dampingRatio = 0.7f)`
- Always use `QzdsPrimitiveMotion.*` durations — never raw `tween(300)`
- Infinite transitions require `enabled: Boolean` guard (stop when not visible)
- `animateXAsState` belongs in Route/Screen; `Animatable` in effects
- Never animate inside `LazyColumn` items without a stable `key`

## Motion Preset Quick Reference

| Preset | Type | Feel | Use for |
|--------|------|------|---------|
| `QzdsMotionPresets.Snappy` | Spring | Crisp, responsive | Button feedback, quick UI |
| `QzdsMotionPresets.Bouncy` | Spring | Playful bounce | Victory, celebration |
| `QzdsMotionPresets.Gentle` | Spring | Soft landing | Dialogs, content reveal |
| `QzdsMotionPresets.Quick` | Tween 100ms | Fast disappear | Exit animations |
| `QzdsMotionPresets.Smooth` | Tween 200ms | Polished transition | State changes |
| `QzdsMotionPresets.Dramatic` | Tween 300ms | Intentional reveal | Entrance, emphasis |
| `QzdsMotionPresets.WrongAnswerShake` | Keyframes 400ms | Error feedback | Wrong answer |
| `QzdsMotionPresets.CorrectAnswerPulse` | Spring | Success bounce | Correct answer |
| `QzdsMotionPresets.VictoryBounce` | Spring low damp | Exuberant bounce | Win screen |

## References

| Topic | File |
|-------|------|
| API decision tree + performance notes | `references/api-selection-guide.md` |
| Effect catalog (all Phase 1 Qzds effects) | `references/effect-catalog.md` |
| Entrance + exit recipes | `references/entrance-recipes.md` |
| Emphasis recipes | `references/emphasis-recipes.md` |
| Celebration recipes | `references/celebration-recipes.md` |
| Transition recipes | `references/transition-recipes.md` |

## Output Rules

- All specs reference `QzdsMotionPresets.*` or `QzdsPrimitiveMotion.*`
- Import from `com.creative.aiquiz.ui.component.effect.*` for Qzds effects
- Import from `com.creative.aiquiz.ui.component.effect.motion.QzdsMotionPresets`
- Import from `com.creative.aiquiz.theme.QzdsPrimitiveMotion`
- Keep generated blocks under 30 lines; split logic into helpers if needed
