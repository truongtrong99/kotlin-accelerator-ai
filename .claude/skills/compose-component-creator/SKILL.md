---
name: compose-component-creator
description: Generate complete composable components from natural language description. Auto-detects project prefix from codebase (or accepts user input). Auto-wires design tokens, follows project conventions, checks for duplicates, chains to preview + review. Use for display, input, container, effect, dialog, and auth component creation.
---

# Compose Component Creator

Generate production-ready composable components for any Kotlin Compose project.

## When to Use

- Creating any new reusable UI component
- Adding a new effect (glitch, shake, pulse, shimmer, reveal, confetti)
- Building a new dialog backed by a scaffold/overlay
- Refactoring a feature-specific composable into a shared component

## Component Types

| Type | Pattern | Exemplar |
|------|---------|---------|
| **display** | Stateless data-in, reads tokens | `AnswerOption`, `QuestionPanel` |
| **input** | Callbacks out, 48dp touch min | `QzdsActionButton`, `QzdsGameButton` |
| **container** | Content slot `content: @Composable () -> Unit` | `DialogScaffold`, `QzdsDialogCard` |
| **effect** | `Modifier` extension + config `data class` + `Animatable` | `QzdsGlitchEffect`, `QzdsShakeEffect` |
| **dialog** | `DialogScaffold` wrapper + `@Immutable` content class | `QzdsInfoDialog` |
| **auth** | Auth-specific UI (sign-in, sign-up, OTP) | `QzdsAuth`, `QzdsEmailAuthDialog` |

## Workflow

### Step 1 — Classify the Component
Parse the description and decide type from the table above.
- Renders data only → **display**
- Has `onClick` / callbacks → **input**
- Wraps arbitrary children → **container**
- Animates via `Modifier` extension → **effect**
- Shown as overlay over blurred background → **dialog**
- Auth-related (sign-in, sign-up, OTP, password) → **auth**

### Step 2 — Detect Component Prefix
Determine the naming prefix before generating anything. Priority order:
1. **User-provided**: If user specifies a prefix (e.g., "use Abc prefix"), use it directly
2. **Codebase detection**: Scan existing component files to find the dominant prefix pattern:
   ```
   Glob: **/ui/component/**/*.kt
   ```
   Extract the most common PascalCase prefix from file names (e.g., files like `QzdsActionButton.kt`, `QzdsGameButton.kt` → prefix is `Qzds`)
3. **No prefix**: If no pattern found and user didn't specify, generate without prefix

Store the detected prefix as `{P}` — use it for all file names, class names, and function names.

### Step 3 — Scout for Duplicates
Run a Glob search before generating anything:
```
Glob: **/ui/component/**/*.kt
```
Scan file names for semantic matches. If a close match exists, extend it rather than creating a new file.

### Step 4 — Load Reference Material
Read these files before writing any code:
- `references/component-patterns.md` — code structures per type
- `references/token-consumption.md` — how to access `{P}Theme.*` tokens
- `references/quality-checklist.md` — pre-output validation

### Step 5 — Determine Output Location

| Type | Package | Directory |
|------|---------|-----------|
Detect base package from existing component files. Then map by type:

| Type | Package | Directory |
|------|---------|-----------|
| display | `{base_package}.component.{feature}` | `.../component/{feature}/` |
| input | `{base_package}.component.button` | `.../component/button/` |
| container | `{base_package}.component.{name}` | `.../component/{name}/` |
| effect | `{base_package}.component.effect` | `.../component/effect/` |
| dialog | `{base_package}.component.dialog` | `.../component/dialog/` |
| auth | `{base_package}.component.auth` | `.../component/auth/` |

### Step 6 — Generate Component

**File name**: `{P}` + Feature + Type in PascalCase (e.g., if prefix is `Qzds` → `QzdsScoreCard.kt`)

Mandatory structure:
1. Package declaration
2. Imports (Compose, theme, other `{P}` components)
3. `@Immutable data class` for config/state (if needed)
4. Main `@Composable` function — modifier as first param with default `Modifier`
5. Body composable (split if >80 lines)
6. `@Preview` composable wrapping with `UniversalBackground` + `HazeState`

Do NOT exceed 200 lines per file — split into separate files if needed.

### Step 7 — Validate Against Checklist
Run through every item in `references/quality-checklist.md` before outputting.

### Step 8 — Chain to Preview
After writing the file, instruct the caller to invoke:
```
/preview-composable {filename}
```

### Step 9 — Chain to Review
After preview confirms output:
```
/review-composable {filename}
```

## Output Naming Rules

- Prefix: `{P}` (detected from codebase or user-provided — see Step 2)
- Suffix by type: `Button`, `Card`, `Dialog`, `Effect`, `Panel`, `Row`, `Counter`, `Indicator`
- Effect modifier extension: `{p}` (lowercase prefix) + camelCase + `Effect` suffix (e.g., `qzdsPulseEffect`)
- UiState class: `{ComponentName}UiState` → `@Stable data class` (if mutable observable), `@Immutable data class` (if pure display)
- Config class: `{ComponentName}Config` → `@Immutable data class` with defaults

## References

| Topic | File |
|-------|------|
| Code patterns per component type | `references/component-patterns.md` |
| Token access + import rules | `references/token-consumption.md` |
| Pre-output quality checklist | `references/quality-checklist.md` |

## Integration Notes

- UI component module depends on theme module — detect theme package from existing imports in component files
- Never import from feature modules — only theme module and component internals
- Haze glassmorphism: display/dialog components accept `HazeState` from caller; effect components are self-contained
- `ImmutableList<T>` (from `kotlinx.collections.immutable`) required for collection parameters to ensure Compose stability
