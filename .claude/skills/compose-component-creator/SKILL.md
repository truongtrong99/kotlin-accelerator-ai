---
name: compose-component-creator
description: Generate complete Qzds* composable components from natural language description. Auto-wires design tokens, follows project conventions, checks for duplicates, chains to preview + review. Use for display, input, container, effect, and dialog component creation.
---

# Compose Component Creator

Generate production-ready `Qzds*` composables for the `ui-components` module.

## When to Use

- Creating any new reusable UI component for the quiz app
- Adding a new effect (glitch, shake, pulse, shimmer, reveal, confetti)
- Building a new dialog backed by `DialogScaffold`
- Refactoring a feature-specific composable into a shared Qzds component

## Component Types

| Type | Pattern | Exemplar |
|------|---------|---------|
| **display** | Stateless data-in, reads tokens | `AnswerOption`, `QuestionPanel` |
| **input** | Callbacks out, 48dp touch min | `QzdsActionButton`, `QzdsGameButton` |
| **container** | Content slot `content: @Composable () -> Unit` | `DialogScaffold` |
| **effect** | `Modifier` extension + config `data class` + `Animatable` | `QzdsGlitchEffect`, `QzdsShakeEffect` |
| **dialog** | `DialogScaffold` wrapper + `@Immutable` content class | `QzdsInfoDialog` |

## Workflow

### Step 1 — Classify the Component
Parse the description and decide type from the table above.
- Renders data only → **display**
- Has `onClick` / callbacks → **input**
- Wraps arbitrary children → **container**
- Animates via `Modifier` extension → **effect**
- Shown as overlay over blurred background → **dialog**

### Step 2 — Scout for Duplicates
Run a Glob search before generating anything:
```
Glob: ui-components/**/*.kt
```
Scan file names for semantic matches. If a close match exists, extend it rather than creating a new file.

### Step 3 — Load Reference Material
Read these files before writing any code:
- `references/component-patterns.md` — code structures per type
- `references/token-consumption.md` — how to access `QzdsTheme.*`
- `references/quality-checklist.md` — pre-output validation

### Step 4 — Determine Output Location

| Type | Package | Directory |
|------|---------|-----------|
| display | `com.creative.aiquiz.ui.component.{feature}` | `ui-components/src/main/kotlin/.../component/{feature}/` |
| input | `com.creative.aiquiz.ui.component.button` | `.../component/button/` |
| container | `com.creative.aiquiz.ui.component.{name}` | `.../component/{name}/` |
| effect | `com.creative.aiquiz.ui.component.effect` | `.../component/effect/` |
| dialog | `com.creative.aiquiz.ui.component.dialog` | `.../component/dialog/` |

### Step 5 — Generate Component

**File name**: `Qzds` + Feature + Type in PascalCase (e.g., `QzdsScoreCard.kt`)

Mandatory structure:
1. Package declaration
2. Imports (Compose, theme, other Qzds components)
3. `@Immutable data class` for config/state (if needed)
4. Main `@Composable` function — modifier as first param with default `Modifier`
5. Body composable (split if >80 lines)
6. `@Preview` composable wrapping with `UniversalBackground` + `HazeState`

Do NOT exceed 200 lines per file — split into separate files if needed.

### Step 6 — Validate Against Checklist
Run through every item in `references/quality-checklist.md` before outputting.

### Step 7 — Chain to Preview
After writing the file, instruct the caller to invoke:
```
/preview-composable {filename}
```

### Step 8 — Chain to Review
After preview confirms output:
```
/review-composable {filename}
```

## Output Naming Rules

- Prefix: always `Qzds`
- Suffix by type: `Button`, `Card`, `Dialog`, `Effect`, `Panel`, `Row`, `Counter`, `Indicator`
- UiState class: `{ComponentName}UiState` → `@Stable data class` (if mutable observable), `@Immutable data class` (if pure display)
- Config class: `{ComponentName}Config` → `@Immutable data class` with defaults

## References

| Topic | File |
|-------|------|
| Code patterns per component type | `references/component-patterns.md` |
| Token access + import rules | `references/token-consumption.md` |
| Pre-output quality checklist | `references/quality-checklist.md` |

## Integration Notes

- This module (`ui-components`) depends on `:theme` — import only from `com.creative.aiquiz.theme.*`
- Never import from feature modules (`:feature:game`, `:feature:menu`, etc.)
- Haze glassmorphism: display/dialog components accept `HazeState` from caller; effect components are self-contained
- `ImmutableList<T>` (from `kotlinx.collections.immutable`) required for collection parameters to ensure Compose stability
