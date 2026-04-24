# Route Pattern

Extracted from `feature/paywall/.../screen/PaywallRoute.kt`.

## Rules

- ViewModel as default parameter: `viewModel: {Feature}ViewModel = koinViewModel()` (testable)
- Collect state with `collectAsStateWithLifecycle()` (lifecycle-aware)
- `LaunchedEffect(Unit)` for event flow collection
- Route owns layout shell; Screen fills content
- SnackbarHostState created with `remember { }` in Route when needed

## Canonical Structure

```kotlin
package com.creative.aiquiz.feature.{feature}.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.creative.aiquiz.feature.{feature}.viewmodel.{Feature}NavEvent
import com.creative.aiquiz.feature.{feature}.viewmodel.{Feature}ViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun {Feature}Route(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    viewModel: {Feature}ViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.navEvent.collect { event ->
            when (event) {
                is {Feature}NavEvent.NavigateBack -> onNavigateBack()
                // handle other nav events
            }
        }
    }

    val onPrimaryAction = remember { viewModel::primaryAction }

    Box(modifier) {
        {Feature}Screen(
            modifier = Modifier.fillMaxSize(),
            uiState = uiState,
            onPrimaryAction = onPrimaryAction,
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

## Callback Memoization

```kotlin
// Direct method reference on ViewModel — stable, no remember needed
onPrimaryAction = viewModel::primaryAction

// Lambda capturing a local — wrap to prevent recomposition
val onItemClick = remember { { item: Item -> viewModel.selectItem(item) } }
```

## BackHandler

Add only when intercepting system back (e.g., show confirm dialog):

```kotlin
BackHandler { viewModel.onBackPressed() }
```
