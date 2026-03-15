# Route Pattern

Extracted from `feature/game/src/main/kotlin/.../screen/GameRoute.kt`.

## Rules

- Route creates ViewModel via `koinViewModel<ConcreteViewModel>()` — never accept ViewModel as parameter
- Collect state with `collectAsStateWithLifecycle()` (lifecycle-aware, no unnecessary recompositions)
- `LaunchedEffect(Unit)` for: one-shot init call + event flow collection in same block
- `SnackbarHostState` created with `remember { SnackbarHostState() }` in Route, passed to Screen
- Route owns the `Box` layout shell; Screen fills content area
- Dialog hosts and Snackbar rendered as siblings inside the `Box`, layered above Screen

## Canonical Structure

```kotlin
package com.creative.aiquiz.feature.{feature}.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.feature.{feature}.viewmodel.{Feature}Event
import com.creative.aiquiz.feature.{feature}.viewmodel.{Feature}ViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun {Feature}Route(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
) {
    val viewModel: {Feature}ViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.onScreenLaunched()          // one-shot init
        viewModel.events.collect { event ->
            when (event) {
                is {Feature}Event.ShowSnackbar -> snackbarHostState.showSnackbar(
                    message = event.message,
                    duration = SnackbarDuration.Short
                )
                is {Feature}Event.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier) {
        {Feature}Screen(
            modifier = Modifier.fillMaxSize(),
            uiState = uiState,
            onPrimaryAction = viewModel::{primaryAction},
            onNavigateBack = onNavigateBack
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(QzdsPrimitiveSpacing.Md)
        )
    }
}
```

## Callback Memoization (when lambdas capture locals)

Only wrap in `remember` when the lambda captures a local that changes:

```kotlin
// Direct method reference on ViewModel — already stable, no remember needed
onPrimaryAction = viewModel::primaryAction

// Lambda capturing a local val — wrap to prevent recomposition
val onItemClick = remember { { item: Item -> viewModel.selectItem(item) } }
```

## BackHandler

Add `BackHandler { }` only when you need to intercept system back (e.g., show a confirm dialog instead of popping):

```kotlin
BackHandler {
    viewModel.onBackPressed()   // e.g., show exit confirmation
}
```
