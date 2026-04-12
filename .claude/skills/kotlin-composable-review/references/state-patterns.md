# State Patterns for Jetpack Compose

## ViewModel Pattern

```kotlin
class FeatureViewModel(
    private val repository: FeatureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeatureUiState())
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()

    private val _events = Channel<FeatureEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun handleAction(action: FeatureAction) {
        when (action) {
            is FeatureAction.LoadData -> loadData()
            is FeatureAction.ItemClicked -> navigateToDetail(action.id)
            is FeatureAction.Retry -> loadData()
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getData()
                .onSuccess { data ->
                    _uiState.update { it.copy(isLoading = false, data = data) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }

    private fun navigateToDetail(id: String) {
        viewModelScope.launch {
            _events.send(FeatureEvent.NavigateToDetail(id))
        }
    }
}
```

## UiState Pattern

```kotlin
data class FeatureUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val data: List<Item> = emptyList(),
    val dialogState: DialogState = DialogState.None
)

sealed interface DialogState {
    data object None : DialogState
    data class Confirm(val message: String) : DialogState
}

sealed interface FeatureAction {
    data object LoadData : FeatureAction
    data class ItemClicked(val id: String) : FeatureAction
    data object Retry : FeatureAction
}

sealed interface FeatureEvent {
    data object NavigateBack : FeatureEvent
    data class NavigateToDetail(val id: String) : FeatureEvent
}
```

## Dialog Pattern

```kotlin
// Dialog state in UiState
data class ScreenUiState(
    val dialogState: DialogState = DialogState.None
)

sealed interface DialogState {
    data object None : DialogState
    data class Error(val message: String) : DialogState
    data class Confirm(val action: PendingAction) : DialogState
}

// Conditional rendering in Route
@Composable
fun ScreenRoute(viewModel: ScreenViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenContent(/*...*/)

    when (val dialog = uiState.dialogState) {
        is DialogState.Error -> ErrorDialog(
            message = dialog.message,
            onDismiss = { viewModel.dismissDialog() }
        )
        is DialogState.Confirm -> ConfirmDialog(
            onConfirm = { viewModel.confirmAction(dialog.action) },
            onDismiss = { viewModel.dismissDialog() }
        )
        DialogState.None -> Unit
    }
}
```

## State Rules

| Rule | Why |
|------|-----|
| `collectAsStateWithLifecycle()` not `collectAsState()` | Lifecycle-aware, stops when inactive |
| Collect in Route, not Screen | Screen is pure UI, no ViewModel awareness |
| `by` delegation for state | Cleaner syntax, auto-unwrap |
| `mutableStateOf()` inside `remember {}` | Survives recomposition |
| `rememberSaveable` for user input | Survives process death |
| `derivedStateOf` for computed values | Reduces unnecessary recompositions |
| Immutable data class for UiState | Stability guarantee for Compose |
| Sealed interface for actions/events | Type-safe, exhaustive when |
