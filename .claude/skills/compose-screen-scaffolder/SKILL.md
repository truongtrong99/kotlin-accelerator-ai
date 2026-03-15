---
name: compose-screen-scaffolder
description: Scaffold a complete screen stack for this Kotlin Compose project. Generates UiState + Event + ViewModel + Screen + Route + DI + NavRoute following exact project architecture (Koin 4, Compose BOM 2025, modular MVVM). Use for adding any new feature screen to the app.
---

# Compose Screen Scaffolder

Generate a full screen stack for this project's modular architecture.

## When to Use

- Adding a new feature screen to any feature module
- Setting up MVVM boilerplate for a new UI flow
- Creating DI wiring for a new ViewModel
- Registering a new navigation route

## Arguments

```
/compose-screen-scaffolder "FeatureName" --module feature:game --description "Brief feature description"
```

| Arg | Required | Example |
|-----|----------|---------|
| `"FeatureName"` | yes | `"Profile"`, `"Settings"`, `"Leaderboard"` |
| `--module` | yes | `feature:game`, `feature:menu`, `feature:leaderboard` |
| `--description` | yes | `"Shows user profile and stats"` |

## Derived Values

From `--module feature:leaderboard`:
- **Module path**: `feature/leaderboard/`
- **Base package**: `com.creative.aiquiz.feature.leaderboard`
- **Gradle module**: `:feature:leaderboard`

From `"Profile"` (FeatureName):
- `{Feature}` = `Profile`
- `{feature}` = `profile` (lowercase, used in subpackages)

## Pre-Generation: Read Reference Files

Before generating any code, read ALL reference files in this skill:

```
.claude/skills/compose-screen-scaffolder/references/route-pattern.md
.claude/skills/compose-screen-scaffolder/references/screen-pattern.md
.claude/skills/compose-screen-scaffolder/references/viewmodel-pattern.md
.claude/skills/compose-screen-scaffolder/references/di-pattern.md
.claude/skills/compose-screen-scaffolder/references/navigation-pattern.md
```

Also read these core source files to confirm current interfaces:
```
core/src/main/kotlin/com/creative/aiquiz/core/di/FeatureModuleInitializer.kt
core/src/main/kotlin/com/creative/aiquiz/core/di/FeatureRegistry.kt
core/src/main/kotlin/com/creative/aiquiz/core/navigation/Routes.kt
core/src/main/kotlin/com/creative/aiquiz/core/navigation/FeatureNavigationRegistry.kt
```

## Generation Workflow

Generate files **in this order** (each depends on the previous):

### Step 1 — UiState + Event
File: `{module-path}/src/main/kotlin/{base-package}/screen/{Feature}UiState.kt`

- `@Immutable data class {Feature}UiState(...)` with `companion object { val initial = ... }`
- `sealed class {Feature}Event { ... }`

### Step 2 — ViewModel
File: `{module-path}/src/main/kotlin/{base-package}/viewmodel/{Feature}ViewModel.kt`

- `class {Feature}ViewModel(...) : ViewModel()`
- `val uiState: StateFlow<{Feature}UiState>` via `.stateIn(viewModelScope, WhileSubscribed(5_000), ...)`
- `val events: SharedFlow<{Feature}Event>` via `MutableSharedFlow.asSharedFlow()`
- Inject `QzDispatchers` for any IO work

### Step 3 — Screen Composable
File: `{module-path}/src/main/kotlin/{base-package}/screen/{Feature}Screen.kt`

- Pure `@Composable` — zero ViewModel dependency
- Parameters: `modifier: Modifier = Modifier`, `uiState: {Feature}UiState`, callback lambdas
- Include a `@Preview` at bottom

### Step 4 — Route Composable
File: `{module-path}/src/main/kotlin/{base-package}/screen/{Feature}Route.kt`

- `koinViewModel<{Feature}ViewModel>()` — ViewModel created here, NOT passed as param
- `collectAsStateWithLifecycle()` for state
- `LaunchedEffect(Unit)` for one-shot init + event collection
- `remember { SnackbarHostState() }` + `SnackbarHost` at `Alignment.BottomCenter`
- Pass `uiState` + stable callbacks to Screen composable

### Step 5 — DI Module
File: `{module-path}/src/main/kotlin/{base-package}/di/{Feature}FeatureModule.kt`

- `internal val {feature}FeatureModule = module { viewModel { {Feature}ViewModel(get(), ...) } }`
- `class {Feature}FeatureInitializer : FeatureModuleInitializer { override val koinModules = listOf({feature}FeatureModule) }`

### Step 6 — Navigation
Files:
- `core/src/main/kotlin/com/creative/aiquiz/core/navigation/Routes.kt` — ADD `@Serializable data object {Feature}RouteData`
- `{module-path}/src/main/kotlin/{base-package}/navigation/{Feature}Navigation.kt` — `{Feature}NavigationProvider`

### Step 7 — Register in Registries
Manually add to:
- `core/.../di/FeatureRegistry.kt` → `KNOWN_FEATURE_INITIALIZERS` list
- `core/.../navigation/FeatureNavigationRegistry.kt` → `KNOWN_NAVIGATION_PROVIDERS` list

## Compile Check

After generating all files, run:
```bash
./gradlew :{gradle-module}:compileDebugKotlin
```

Fix any errors before reporting completion.

## File Size Rule

Keep each generated file under 200 lines. If ViewModel logic grows large, extract a manager/use-case class.

## Primary Agents

fullstack-developer, kotlin-composable-reviewer
