# Quality Checklist

Run every item before outputting a generated component. Fix all failures before writing the file.

---

## Naming

- [ ] File name starts with `Qzds` in PascalCase (e.g., `QzdsScoreCard.kt`)
- [ ] Effect modifier extension: `qzds` prefix + camelCase + `Effect` suffix (e.g., `qzdsPulseEffect`)
- [ ] UiState class: `{ComponentName}UiState` or `{ComponentName}Content` (for dialogs)
- [ ] Config class: `{ComponentName}Config`
- [ ] Preview function: `private fun {ComponentName}Preview()`

## Package

- [ ] Display/feature: `com.creative.aiquiz.ui.component.{feature}` (e.g., `.game.answer`, `.menu`, `.leaderboard`)
- [ ] Input/button: `com.creative.aiquiz.ui.component.button`
- [ ] Effect: `com.creative.aiquiz.ui.component.effect`
- [ ] Dialog: `com.creative.aiquiz.ui.component.dialog`
- [ ] No imports from `:feature:*` modules — only `:theme`, `:ui-components` internals, Compose

## Composable Signature

- [ ] First parameter: `modifier: Modifier = Modifier` (display/container) or `modifier: Modifier` without default (input/button — caller always sizes)
- [ ] No `Context`, `ViewModel`, or `NavController` parameters
- [ ] Callbacks typed as lambdas: `onClick: () -> Unit`, `onConfirm: (String) -> Unit`
- [ ] No `() -> Unit?` callbacks — use `(() -> Unit)?` if optional, not nullable return

## State & Stability

- [ ] Pure display state class: `@Immutable data class`
- [ ] Observable/mutable state class: `@Stable data class`
- [ ] Effect config class: `@Immutable data class` with all fields defaulted
- [ ] Dialog content class: `@Immutable data class` with `companion object { val sample = ... }`
- [ ] Collection parameters: `ImmutableList<T>` not `List<T>`

## Token Usage

- [ ] Zero hardcoded `Color(0xFF...)` literals — use `QzdsPrimitiveColors.*` or `QzdsTheme.colors.*`
- [ ] Zero raw `.dp` literals — use `QzdsPrimitiveSpacing.*` or `QzdsTheme.spacing.*`
- [ ] Zero raw `Int` durations in `tween()`/`animateTo()` — use `QzdsPrimitiveMotion.*` or `QzdsTheme.motion.*`
- [ ] Zero inline `TextStyle(fontSize = X.sp)` — use `QzdsTheme.typography.*`
- [ ] Touch targets on interactive elements: min `QzdsPrimitiveSpacing.Xxxl` (48.dp)

## Effects

- [ ] Effect Modifier uses `composed { }` (not `@Composable`) when it holds `remember`/`LaunchedEffect`
- [ ] Uses `trigger: Int` pattern — caller increments to fire, not Boolean toggle
- [ ] Config data class has defaults for all fields so `config = QzdsXxxConfig()` is always valid

## Dialog

- [ ] Splits into `QzdsXxxDialog` wrapper (uses `DialogScaffold`) and `QzdsXxxDialogBody` (pure composable)
- [ ] Wrapper accepts `content: QzdsXxxContent?` — null means hidden, non-null means visible
- [ ] Body composable has `.clickable { }` on its root to consume backdrop click propagation
- [ ] `HazeState` accepted as parameter, not created with `rememberHazeState()` inside

## Preview

- [ ] Every file has at least one `@Preview` `@Composable` function
- [ ] Display/dialog previews: wrap with `Box(Modifier.fillMaxSize())`, `UniversalBackground`, `rememberHazeState()`
- [ ] Effect previews: include a `Button { trigger++ }` to allow interactive testing in Studio
- [ ] Preview uses `companion object { val sample }` data when available

## File Size

- [ ] File stays under 200 lines — split body composable to separate file if exceeded
- [ ] No nested classes beyond 3 levels deep
- [ ] Single public composable per file (previews and body split are exceptions)
