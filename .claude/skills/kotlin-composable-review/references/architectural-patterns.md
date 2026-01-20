# Architectural Patterns for Jetpack Compose

## Route/Screen Pattern

### Route (Integration Layer)

Responsibilities: ViewModel injection, state collection, event handling, navigation.

```kotlin
@Composable
fun FeatureRoute(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeatureViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Event collection - one-time effects
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is FeatureEvent.NavigateBack -> onNavigateBack()
                is FeatureEvent.NavigateToDetail -> onNavigateToDetail(event.id)
            }
        }
    }

    FeatureScreen(
        modifier = modifier,
        uiState = uiState,
        onAction = viewModel::handleAction
    )

    // Dialogs rendered conditionally
    when (val dialog = uiState.dialogState) {
        is DialogState.Confirm -> ConfirmDialog(
            message = dialog.message,
            onConfirm = { viewModel.handleAction(Action.ConfirmDialog) },
            onDismiss = { viewModel.handleAction(Action.DismissDialog) }
        )
        DialogState.None -> Unit
    }
}
```

### Screen (Pure UI Layer)

Responsibilities: Render UI from state, emit user actions via callbacks.

```kotlin
@Composable
internal fun FeatureScreen(
    uiState: FeatureUiState,
    onAction: (FeatureAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier) { padding ->
        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.error != null -> ErrorMessage(
                error = uiState.error,
                onRetry = { onAction(FeatureAction.Retry) }
            )
            else -> FeatureContent(
                data = uiState.data,
                onItemClick = { onAction(FeatureAction.ItemClicked(it)) },
                modifier = Modifier.padding(padding)
            )
        }
    }
}
```

**Key Rules:**
- Screen NEVER references ViewModel
- Screen receives state as immutable parameter
- Screen emits actions via lambda callbacks
- Screen is `internal` visibility (not part of public API)

## State Management

### ViewModel Pattern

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

### UiState Pattern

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

## Lambda Stability

### Problem: Unstable Lambdas

```kotlin
// BAD: Creates new lambda instance on every recomposition
@Composable
fun Parent(viewModel: ViewModel) {
    Child(onClick = { viewModel.doSomething() }) // Unstable!
}

// GOOD: Method reference is stable
@Composable
fun Parent(viewModel: ViewModel) {
    Child(onClick = viewModel::doSomething) // Stable
}

// GOOD: Lambda from parameter is stable
@Composable
fun Parent(onAction: (Action) -> Unit) {
    Child(onClick = { onAction(Action.Click) }) // Stable (captured lambda is stable)
}
```

### Callback Patterns

```kotlin
// Prefer single action handler over multiple lambdas
// BAD: Multiple unstable lambdas
@Composable
fun ItemCard(
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit
)

// GOOD: Single sealed action
@Composable
fun ItemCard(
    onAction: (ItemAction) -> Unit
)

sealed interface ItemAction {
    data object Edit : ItemAction
    data object Delete : ItemAction
    data object Share : ItemAction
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

## Anti-Patterns

| Anti-Pattern | Problem | Solution |
|--------------|---------|----------|
| ViewModel in Screen | Not testable, tight coupling | Pass state + callbacks |
| State collection in Screen | Wrong layer | Collect in Route |
| Navigation in Screen | Side effect in UI | Emit event, handle in Route |
| Multiple boolean flags | State explosion | Sealed class for states |
| Inline lambda to child | Unstable, causes recomposition | Method reference or param |
