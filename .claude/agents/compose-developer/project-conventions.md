# Convention Discovery Protocol

Instead of hardcoded rules, discover the project's conventions at runtime. Run these checks **once** at the start of each invocation.

---

## 1. Project Type Detection

```
Has commonMain/androidMain?  ──► KMP project
Has build.gradle with android plugin?  ──► Android project
Multiple build.gradle files?  ──► Multi-module
Single build.gradle?  ──► Single-module
```

## 2. Design System Discovery

Search for existing token/theme objects the project uses:

| What to Find | Grep Pattern | Common Names |
|--------------|-------------|--------------|
| Colors | `object.*Color` or `val.*Color` in theme files | `AppColors`, `*Theme.colors`, `*Palette` |
| Spacing/Dimens | `object.*Spacing\|Dimen` | `AppSpacing`, `*Theme.spacing`, `Dimens` |
| Typography | `object.*Typography\|Type` | `AppTypography`, `*Theme.typography` |
| Shapes | `object.*Shape` | `AppShapes`, `*Theme.shapes` |
| Motion/Animation | `object.*Motion\|Animation\|Duration` | `MotionTokens`, `AnimationDefaults` |

**Rule**: If design tokens exist, use them exclusively. Zero hardcoded values.
**Rule**: If no design tokens exist, use Material 3 defaults (`MaterialTheme.*`).

## 3. Naming Convention Discovery

Scan existing `@Composable` functions to detect patterns:

| Check | How | Example Findings |
|-------|-----|-----------------|
| Component prefix | `Grep` for `^fun [A-Z]` in UI files | `Qzds*`, `App*`, `My*`, no prefix |
| Effect naming | `Grep` for `fun Modifier\.` | `qzds*Effect`, `app*Effect` |
| File naming | `Glob` for `*.kt` in UI package | PascalCase matching composable name |
| State classes | `Grep` for `UiState\|ViewState\|ScreenState` | `*UiState`, `*ViewState` |
| Package structure | `ls` on UI source dirs | `component/`, `ui/`, `screen/` |

**Rule**: Match whatever pattern the project already uses. Don't invent new conventions.

## 4. Architecture Pattern Discovery

| Check | How | Indicates |
|-------|-----|-----------|
| `Grep` for `koinViewModel\|hiltViewModel\|viewModel()` | DI framework | Koin / Hilt / Manual |
| `Grep` for `Route.*@Composable` and `Screen.*@Composable` | Screen pattern | Route/Screen split vs single file |
| `Grep` for `collectAsStateWithLifecycle\|collectAsState` | State collection | Lifecycle-aware or not |
| `Grep` for `NavHost\|NavController\|Navigator` | Navigation | Compose Nav / Voyager / Decompose |
| `Grep` for `ImmutableList\|persistentListOf` | Collection stability | kotlinx.collections.immutable used |

## 5. Universal Compose Conventions

These apply to **all** Kotlin Compose projects regardless of structure:

### Composable Signatures
- `modifier: Modifier = Modifier` as first param (display/container)
- `modifier: Modifier` without default for interactive components (caller must size)
- Callbacks as typed lambdas: `onClick: () -> Unit`, `onValueChange: (T) -> Unit`
- Optional callbacks: `(() -> Unit)?`, never `() -> Unit?`

### State & Stability
- `@Immutable` on pure display data classes
- `@Stable` on data classes with observable/mutable fields
- `ImmutableList<T>` over `List<T>` for composable params (if project uses kotlinx-collections)
- Effect config classes: `@Immutable data class` with all fields defaulted

### Screen Architecture
- Route/integration layer: creates ViewModel, collects state, passes callbacks
- Screen/render layer: pure composable, no ViewModel/NavController params
- `collectAsStateWithLifecycle()` preferred over `collectAsState()`

### Effects
- Modifier extensions use `composed {}` when they need `remember`/`LaunchedEffect`
- Trigger pattern: `trigger: Int` (caller increments to fire), not Boolean toggle
- `drawWithContent` for canvas-level effects; `graphicsLayer` for transforms

### Previews
- Every file has at least one `@Preview` function
- Use sample data (companion object or preview provider)
- Wrap with appropriate background/theme for realistic rendering

### Token-Backed Components
- Wrap Material 3 components with project token system (`{Prefix}Theme.*`)
- Zero hardcoded values — every color, spacing, shape, typography from tokens
- One component per file, file name = composable name (PascalCase)
- Place in UI module organized by type: `component/button/`, `component/text/`, `component/surface/`
- Include `@Preview` with theme wrapper for each component

### Source Screen Recreation
- Rebuilds the actual UI from visual source (screenshot, Figma frame, Stitch screen)
- Pure UI only — no ViewModel, NavController, or side effects
- Each source screen → one `{Prefix}{ScreenName}Recreation.kt` file
- Use ONLY token-backed components and `{Prefix}Theme.*` accessors — zero hardcoded values
- Realistic placeholder data (names, numbers, dates), not "Lorem ipsum"
- Match source layout faithfully: column/row structure, spacing, alignment, hierarchy
- Images represented as colored `Box` placeholders or `painterResource` with placeholder drawable
- Place alongside showcase in `component/showcase/` package
- Include `@Preview` for both light and dark themes

### Token Showcase Screen
- Single `LazyColumn` screen displaying all token-backed components
- Organized into sections: Colors → Typography → Spacing/Shapes → Components
- Each section uses a `ShowcaseSectionHeader` for visual separation
- Include `@Preview` for both light and dark themes
- Place in `component/showcase/` package
- If tokens sourced from screenshot/Figma/Stitch, include source reference at top of screen
- Use only token-backed components (never raw Material components) in showcase

### File Organization
- One primary public composable per file
- PascalCase file names matching the primary composable
- Split large files: wrapper + body pattern for dialogs/complex components
