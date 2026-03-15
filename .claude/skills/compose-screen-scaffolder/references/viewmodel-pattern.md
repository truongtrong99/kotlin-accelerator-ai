# ViewModel Pattern

Extracted from `feature/game/src/main/kotlin/.../viewmodel/GameViewModel.kt` and `GameScreenUiState.kt`.

## Rules

- Extend `ViewModel()` directly — no base class
- `uiState` exposed as `StateFlow` via `.stateIn(viewModelScope, WhileSubscribed(5_000), initial)`
- One-shot events via `MutableSharedFlow` → exposed as `SharedFlow` via `.asSharedFlow()`
- Inject `QzDispatchers` for any IO; never use `Dispatchers.IO` directly
- `_uiState` private mutable; `uiState` public read-only
- Use `viewModelScope.launch { }` for async work — scope cancels on ViewModel clear
- Use `ScopeQualifier.FACTORY` when injecting a coroutine scope (not ViewModel scope)

## UiState

```kotlin
package com.creative.aiquiz.feature.{feature}.screen

import androidx.compose.runtime.Immutable

@Immutable
data class {Feature}UiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // feature-specific fields...
) {
    companion object {
        val initial = {Feature}UiState()
    }
}
```

## Event

```kotlin
package com.creative.aiquiz.feature.{feature}.viewmodel

sealed class {Feature}Event {
    data class ShowSnackbar(val message: String) : {Feature}Event()
    data object NavigateBack : {Feature}Event()
    // add feature-specific one-shot events
}
```

## ViewModel

```kotlin
package com.creative.aiquiz.feature.{feature}.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.feature.{feature}.screen.{Feature}UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class {Feature}ViewModel(
    private val dispatchers: QzDispatchers,
    // inject service/repository dependencies here
) : ViewModel() {

    private val _uiState = MutableStateFlow({Feature}UiState.initial)
    val uiState: StateFlow<{Feature}UiState> = _uiState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = {Feature}UiState.initial
        )

    private val _events = MutableSharedFlow<{Feature}Event>()
    val events: SharedFlow<{Feature}Event> = _events.asSharedFlow()

    fun onScreenLaunched() {
        // Called from Route's LaunchedEffect(Unit) — trigger initial data load
        loadData()
    }

    fun onPrimaryAction() {
        viewModelScope.launch {
            // business logic
            _uiState.update { it.copy(isLoading = true) }
            // ...
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadData() {
        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true) }
            // fetch data...
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
```

## StateFlow from upstream Flow

When deriving state from a repository/manager flow, use `map + stateIn` (as in GameViewModel):

```kotlin
val uiState: StateFlow<{Feature}UiState> = someRepository.dataFlow
    .map { data -> data.to{Feature}UiState() }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = {Feature}UiState.initial
    )
```

## MockK + Result Pitfall (Testing)

Do NOT mock `UseCase<Input, Result<T>>` — MockK breaks with `Result` inline class.
Instantiate the real UseCase with a mocked service interface instead:

```kotlin
private val mockService: SomeService = mockk()
private val realUseCase = SomeUseCase(mockService)
// coEvery { mockService.method(any()) } returns Result.success(data)
```
