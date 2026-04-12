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
- Screen is `internal` visibility

## Lambda Stability

```kotlin
// BAD: New lambda instance on every recomposition
@Composable
fun Parent(viewModel: ViewModel) {
    Child(onClick = { viewModel.doSomething() }) // Unstable!
}

// GOOD: Method reference is stable
@Composable
fun Parent(viewModel: ViewModel) {
    Child(onClick = viewModel::doSomething)
}

// GOOD: Lambda from parameter is stable
@Composable
fun Parent(onAction: (Action) -> Unit) {
    Child(onClick = { onAction(Action.Click) })
}
```

### Callback Patterns

```kotlin
// Prefer single action handler over multiple lambdas
// BAD: Multiple unstable lambdas
@Composable
fun ItemCard(onEdit: () -> Unit, onDelete: () -> Unit, onShare: () -> Unit)

// GOOD: Single sealed action
@Composable
fun ItemCard(onAction: (ItemAction) -> Unit)

sealed interface ItemAction {
    data object Edit : ItemAction
    data object Delete : ItemAction
    data object Share : ItemAction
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
