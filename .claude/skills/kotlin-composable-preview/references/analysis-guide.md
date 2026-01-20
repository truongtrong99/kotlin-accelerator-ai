# Composable Analysis Guide

How to analyze a Composable function to generate appropriate previews.

## Step 1: Extract Function Signature

Identify:
- Function name
- Parameters (required vs optional with defaults)
- Parameter types

```kotlin
// Example analysis:
@Composable
fun QzdsSyncIndicator(
    modifier: Modifier = Modifier,      // optional, has default
    state: SyncIndicatorState           // required, sealed class
)
```

## Step 2: Classify State Parameters

### Data Class States

Look for `data class` definitions in the same file or imports.

```kotlin
data class QzdsAuthDialogUiState(
    val isAuthenticating: Boolean = false,
    val errorMessage: String? = null
)
```

**Preview strategy**: Create previews for meaningful combinations:
- Default state
- Each boolean = true
- Nullable fields with values

### Sealed Class States

Look for `sealed class` or `sealed interface` definitions.

```kotlin
sealed class SyncIndicatorState {
    data object Syncing : SyncIndicatorState()
    data class Success(val message: String) : SyncIndicatorState()
    data class Error(val message: String) : SyncIndicatorState()
}
```

**Preview strategy**: Create separate @Preview for EACH subtype.

### Enum States

```kotlin
enum class AnswerState {
    IDLE, SELECTED, CORRECT, INCORRECT, ELIMINATED
}
```

**Preview strategy**: Show all variants in Column, or separate previews for key states.

## Step 3: Identify Dependencies

### HazeState Dependency

If parameter includes `hazeState: HazeState`:

```kotlin
@Composable
fun AnswerOption(
    modifier: Modifier = Modifier,
    uiState: AnswerOptionUiState,
    hazeState: HazeState,  // <-- Haze dependency
    onClick: () -> Unit = {}
)
```

**Preview setup required**:
```kotlin
val hazeState = rememberHazeState()
UniversalBackground(Modifier.fillMaxSize().hazeSource(hazeState))
```

### Dialog Dependency

If uses `Dialog(...)`:

```kotlin
Dialog(onDismissRequest = { ... }) { ... }
```

**Preview note**: Dialog renders as overlay, preview works directly.

## Step 4: Callback Analysis

Identify callback parameters:
- `onClick: () -> Unit`
- `onDismiss: () -> Unit`
- `onSignInClick: () -> Unit`

**Preview strategy**: Use empty lambdas `{}`

## Step 5: Modifier Analysis

Check required vs optional modifier:
- `modifier: Modifier` → optional, use `Modifier` or customize
- `modifier: Modifier` (no default) → required, provide sizing

Common patterns:
```kotlin
// Full width button
Modifier.width(300.dp).height(45.dp)

// Full size container
Modifier.fillMaxWidth().wrapContentHeight()

// Fixed size avatar
Modifier.size(IconSizeHuge)
```

## Step 6: Determine Preview Count

| Scenario | Preview Count |
|----------|---------------|
| Simple component, no states | 1 |
| Data class with 2-3 boolean flags | 2-3 (key combinations) |
| Sealed class with N subtypes | N (one per subtype) |
| Enum with N values | 1 (Column with all) or N (separate) |
| Component with variants (colors, tiers) | 1 (Column/Row showing all) |

## Step 7: Generate Preview Names

Pattern: `{ComponentName}{State}Preview`

Examples:
- `QzdsSyncIndicatorSyncingPreview`
- `QzdsSyncIndicatorSuccessPreview`
- `QzdsSyncIndicatorErrorPreview`
- `QzdsAuthDialogPreview` (default)
- `QzdsAuthDialogAuthenticatingPreview`
- `QzdsAuthDialogErrorPreview`

## Checklist Before Writing

- [ ] Function signature extracted
- [ ] All state classes identified
- [ ] Dependencies noted (Haze, Dialog, etc.)
- [ ] Preview count determined
- [ ] Preview names drafted
- [ ] Sample data prepared
