# Screen Pattern

Extracted from `feature/paywall/.../screen/PaywallScreen.kt`.

## Rules

- Pure `@Composable` — no ViewModel, no Koin, no coroutines
- All data via `@Immutable` UiState; all actions via callback lambdas
- First param: `modifier: Modifier = Modifier` — propagate to root layout
- Callback params have default `= {}` so previews work without wiring
- `@Preview` at bottom, `private`, exercising meaningful states
- Use `key(stableId)` inside `forEach` loops

## Canonical Structure

```kotlin
package com.creative.aiquiz.feature.{feature}.screen

import androidx.compose.foundation.layout.*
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
        uiState = {Feature}UiState()
    )
}
```

## UiState-Driven Rendering

```kotlin
// Good — driven by uiState
if (uiState.isLoading) { CircularProgressIndicator() }

// Bad — duplicates ViewModel state locally
var isLoading by remember { mutableStateOf(false) }
```

## Qzds Components

Prefer `Qzds*` from `:ui-components` over raw Material3:

```kotlin
QzdsActionButton(modifier, iconRes, contentDescription) { onClick() }
QzdsGameButton(modifier, uiState) { onClick() }
```

## Design Tokens

```kotlin
QzdsPrimitiveSpacing.Xs / .Sm / .Md / .Lg / .Xl   // spacing
QzdsPrimitiveColors.*                                // colors
QzdsPrimitiveShape.*                                 // shapes
QzdsPrimitiveMotion.*                                // animation durations/easing
QzdsTheme.typography.*                               // text styles
```

## Animation (mandatory)

All state-driven transitions must be animated:
```kotlin
AnimatedContent(targetState = uiState.isLoading, ...) { ... }
animateColorAsState(targetValue = if (selected) ... else ..., ...)
```
