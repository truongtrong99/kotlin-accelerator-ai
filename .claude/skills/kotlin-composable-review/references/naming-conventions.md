# Naming Conventions for Kotlin Compose

## File Naming

| Type | Pattern | Example |
|------|---------|---------|
| Route | `[Feature]Route.kt` | `UserProfileRoute.kt` |
| Screen | `[Feature]Screen.kt` | `UserProfileScreen.kt` |
| UiState | `[Feature]UiState.kt` | `UserProfileUiState.kt` |
| ViewModel | `[Feature]ViewModel.kt` | `UserProfileViewModel.kt` |
| Component | `[ComponentName].kt` | `ProfileAvatar.kt` |
| Dialog | `[Feature]Dialog.kt` | `ConfirmDeleteDialog.kt` |

## Package Structure

```
feature/[feature-name]/
├── [Feature]Route.kt         # Navigation integration
├── [Feature]Screen.kt        # Pure UI composable
├── [Feature]UiState.kt       # UI state, actions, events
├── [Feature]ViewModel.kt     # State management
└── components/               # Feature-specific components
    └── [Component].kt
```

## Composable Function Names

```kotlin
// Route - handles integration
@Composable
fun UserProfileRoute(...)

// Screen - main content (internal)
@Composable
internal fun UserProfileScreen(...)

// Reusable component
@Composable
fun ProfileAvatar(...)

// Preview
@Preview
@Composable
private fun UserProfileScreenPreview()
```

## Parameter Ordering

```kotlin
@Composable
fun Component(
    // 1. Required state/data parameters
    uiState: ComponentUiState,
    data: List<Item>,

    // 2. Modifier (with default)
    modifier: Modifier = Modifier,

    // 3. Optional parameters with defaults
    isEnabled: Boolean = true,

    // 4. Callback lambdas
    onClick: () -> Unit = {},
    onAction: (Action) -> Unit = {},

    // 5. Content slot (if applicable)
    content: @Composable () -> Unit = {}
)
```

## State & Event Naming

```kotlin
// UiState - data class with current state
data class UserProfileUiState(
    val isLoading: Boolean = false,
    val userName: String = "",
    val avatarUrl: String? = null,
    val error: String? = null
)

// Action - user intentions (sealed interface)
sealed interface UserProfileAction {
    data object RefreshProfile : UserProfileAction
    data class UpdateName(val name: String) : UserProfileAction
    data object SignOut : UserProfileAction
}

// Event - one-time effects (sealed interface)
sealed interface UserProfileEvent {
    data object NavigateToLogin : UserProfileEvent
    data class ShowSnackbar(val message: String) : UserProfileEvent
}
```

## Variable Naming

```kotlin
// State collection
val uiState by viewModel.uiState.collectAsStateWithLifecycle()

// Local state
var isExpanded by remember { mutableStateOf(false) }
val scrollState = rememberScrollState()

// Derived state
val isValid by remember {
    derivedStateOf { name.isNotBlank() && email.contains("@") }
}

// Callbacks
onItemClick: (Item) -> Unit
onDismiss: () -> Unit
onValueChange: (String) -> Unit
```

## Boolean Naming

```kotlin
// Use positive names
val isLoading: Boolean      // Not: isNotLoaded
val isEnabled: Boolean      // Not: isDisabled
val isVisible: Boolean      // Not: isHidden
val hasError: Boolean       // Not: noError

// Prefix conventions
is[Adjective]   // isLoading, isValid, isSelected
has[Noun]       // hasError, hasData, hasPermission
can[Verb]       // canSubmit, canEdit, canDelete
should[Verb]    // shouldRefresh, shouldAnimate
```

## Avoid

| Bad | Good | Reason |
|-----|------|--------|
| `userProf` | `userProfile` | No abbreviations |
| `btn` | `button` | Full words |
| `lst` | `items` or `list` | Descriptive |
| `data1` | `primaryData` | Meaningful names |
| `handleClick` | `onClick` | Compose convention |
| `setLoading` | `isLoading` | State, not setter |
| `vm` | `viewModel` | No abbreviations |
| `ctx` | `context` | No abbreviations |
