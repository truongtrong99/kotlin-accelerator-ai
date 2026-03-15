# Screen Pattern

Extracted from `feature/game/src/main/kotlin/.../screen/GameScreenCompose.kt`.

## Rules

- Pure `@Composable` — no ViewModel, no koin, no coroutines
- All data arrives via `@Immutable` UiState; all actions via callback lambdas
- First param is always `modifier: Modifier = Modifier` — propagate to root layout
- Callback params have default no-op values `= {}` so previews work without wiring
- `@Preview` functions at bottom, `private`, exercising meaningful states
- Use `key(stableId)` inside `forEach` loops for correct recomposition

## Canonical Structure

```kotlin
package com.creative.aiquiz.feature.{feature}.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing

@Composable
fun {Feature}Screen(
    modifier: Modifier = Modifier,
    uiState: {Feature}UiState,
    onPrimaryAction: () -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    Box(modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = QzdsPrimitiveSpacing.Md)
                .align(Alignment.Center)
        ) {
            // Screen content driven entirely by uiState
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun {Feature}ScreenPreview() {
    {Feature}Screen(
        modifier = Modifier.fillMaxSize(),
        uiState = {Feature}UiState.initial
    )
}
```

## UiState-Driven Rendering

Derive all rendering from `uiState` fields — never hoist local state that mirrors ViewModel state:

```kotlin
// Good — driven by uiState
if (uiState.isLoading) {
    CircularProgressIndicator()
}

// Bad — duplicates ViewModel state locally
var isLoading by remember { mutableStateOf(false) }
```

## Qzds Component Usage

Prefer Qzds-prefixed components from `:ui-components` module over raw Material3 components:

```kotlin
// Prefer
QzdsActionButton(modifier, iconRes, contentDescription) { onClick() }

// Only use raw M3 if no Qzds equivalent exists
Button(onClick = onPrimaryAction) { Text("Action") }
```

## Spacing Tokens

Always use `QzdsPrimitiveSpacing.*` instead of hardcoded `Dp` values:

```kotlin
QzdsPrimitiveSpacing.Xs   // extra-small
QzdsPrimitiveSpacing.Sm   // small
QzdsPrimitiveSpacing.Md   // medium
QzdsPrimitiveSpacing.Lg   // large
QzdsPrimitiveSpacing.Xl   // extra-large
```
