# ViewModel Pattern

Extracted from `feature/paywall/.../viewmodel/PaywallViewModel.kt` and `PaywallUiState.kt`.

## Rules

- Extend `ViewModel()` directly — no base class
- `uiState` exposed as `StateFlow` via `.stateIn(viewModelScope, WhileSubscribed(5_000), initial)`
- One-shot events via `MutableSharedFlow` → `.asSharedFlow()`
- Inject `QzDispatchers` for IO; never use `Dispatchers.IO` directly
- Use `viewModelScope.launch { }` for async work
- For complex state derived from multiple flows, use `combine` + `stateIn`

## UiState (in `viewmodel/` package)

```kotlin
package com.creative.aiquiz.feature.{feature}.viewmodel

import androidx.compose.runtime.Immutable

@Immutable
data class {Feature}UiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // feature-specific fields...
)
```

Note: default constructor serves as initial state — no `companion object` needed.

## Nav Event

```kotlin
sealed interface {Feature}NavEvent {
    data object NavigateBack : {Feature}NavEvent
    // add feature-specific navigation events
}
```

## ViewModel — Simple (MutableStateFlow)

```kotlin
package com.creative.aiquiz.feature.{feature}.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

class {Feature}ViewModel(
    private val dispatchers: QzDispatchers,
    // inject use cases/services
) : ViewModel() {

    private val _uiState = MutableStateFlow({Feature}UiState())
    val uiState: StateFlow<{Feature}UiState> = _uiState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), {Feature}UiState())

    private val _navEvent = MutableSharedFlow<{Feature}NavEvent>()
    val navEvent: SharedFlow<{Feature}NavEvent> = _navEvent.asSharedFlow()

    fun onPrimaryAction() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // business logic...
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

## ViewModel — Combined (multiple upstream flows)

When deriving from repository/manager flows, use `combine` + private `LocalState`:

```kotlin
class {Feature}ViewModel(
    private val someManager: SomeManager,
) : ViewModel() {

    private val _localState = MutableStateFlow(LocalState())

    val uiState: StateFlow<{Feature}UiState> = combine(
        someManager.dataFlow,
        _localState
    ) { data, local ->
        {Feature}UiState(
            isLoading = data == null,
            errorMessage = local.errorMessage,
            // map fields...
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), {Feature}UiState())

    private data class LocalState(
        val errorMessage: String? = null,
    )
}
```

## MockK + Result Pitfall (Testing)

Do NOT mock `UseCase<Input, Result<T>>` — MockK breaks with `Result` inline class.
Instantiate real UseCase with mocked service:

```kotlin
private val mockService: SomeService = mockk()
private val realUseCase = SomeUseCase(mockService)
```
