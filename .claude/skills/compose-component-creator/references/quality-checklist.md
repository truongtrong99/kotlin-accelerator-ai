# Quality Checklist

Run every item before outputting a generated component. Fix all failures before writing the file.

---

## Naming

- [ ] File name starts with detected prefix `{P}` in PascalCase (e.g., `{P}ScoreCard.kt`)
- [ ] Effect modifier extension: `{p}` (lowercase prefix) + camelCase + `Effect` suffix (e.g., `{p}PulseEffect`)
- [ ] UiState class: `{ComponentName}UiState` or `{ComponentName}Content` (for dialogs)
- [ ] Config class: `{ComponentName}Config`
- [ ] Preview function: `private fun {ComponentName}Preview()`

## Package

- [ ] Package matches detected project structure (scan existing components for base package)
- [ ] Display/feature: `{base_package}.component.{feature}`
- [ ] Input/button: `{base_package}.component.button`
- [ ] Effect: `{base_package}.component.effect`
- [ ] Dialog: `{base_package}.component.dialog`
- [ ] Auth: `{base_package}.component.auth`
- [ ] No imports from feature modules — only theme module and component internals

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

- [ ] Zero hardcoded `Color(0xFF...)` literals — use `{P}PrimitiveColors.*` or `{P}Theme.colors.*`
- [ ] Zero raw `.dp` literals — use `{P}PrimitiveSpacing.*` or `{P}Theme.spacing.*`
- [ ] Zero raw `Int` durations in `tween()`/`animateTo()` — use `{P}PrimitiveMotion.*` or `{P}Theme.motion.*`
- [ ] Zero inline `TextStyle(fontSize = X.sp)` — use `{P}Theme.typography.*`
- [ ] Touch targets on interactive elements: min `{P}PrimitiveSpacing.Xxxl` (48.dp)

## Effects

- [ ] Effect Modifier uses `composed { }` (not `@Composable`) when it holds `remember`/`LaunchedEffect`
- [ ] Uses `trigger: Int` pattern — caller increments to fire, not Boolean toggle
- [ ] Config data class has defaults for all fields so `config = {P}XxxConfig()` is always valid

## Dialog

- [ ] Splits into `{P}XxxDialog` wrapper (uses scaffold) and `{P}XxxDialogBody` (pure composable)
- [ ] Wrapper accepts `content: {P}XxxContent?` — null means hidden, non-null means visible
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
