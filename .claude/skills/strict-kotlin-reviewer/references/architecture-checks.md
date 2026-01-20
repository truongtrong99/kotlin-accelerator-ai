# Architecture Checks

## MVVM Layer Violations (Major)

### ViewModel accessing View
```kotlin
// BAD: View references in ViewModel
class MyViewModel : ViewModel() {
    lateinit var textView: TextView  // View in ViewModel
}

// GOOD: Expose state only
class MyViewModel : ViewModel() {
    private val _text = MutableStateFlow("")
    val text: StateFlow<String> = _text.asStateFlow()
}
```

### Business Logic in UI
```kotlin
// BAD: Complex logic in Composable
@Composable
fun Screen() {
    val result = items.filter { it.isActive }.map { calculateScore(it) }
}

// GOOD: Logic in ViewModel
@Composable
fun Screen(viewModel: ScreenViewModel) {
    val result by viewModel.processedItems.collectAsState()
}
```

## Dependency Injection Issues (Major)

```kotlin
// BAD: Manual instantiation
class MyViewModel : ViewModel() {
    private val repo = UserRepository()  // Not injected
}

// GOOD: Constructor injection
class MyViewModel @Inject constructor(
    private val repo: UserRepository
) : ViewModel()
```

## Scope Violations (Major)

```kotlin
// BAD: Activity scope in ViewModel
fun loadData(activity: Activity) {
    activity.lifecycleScope.launch { ... }
}

// GOOD: ViewModel scope
fun loadData() {
    viewModelScope.launch { ... }
}
```

## Circular Dependencies (Critical)

```kotlin
// BAD: ViewModel ↔ View bidirectional reference
class MyViewModel { var fragment: MyFragment? = null }

// GOOD: Unidirectional flow
View → ViewModel → Repository → DataSource
```

## Context Leaks (Major)

```kotlin
// BAD: Singleton holding Activity context
object AppManager { var context: Context? = null }

// GOOD: Application context only
object AppManager { lateinit var appContext: Context }
```

## Missing Abstraction (Minor)

```kotlin
// BAD: ViewModel directly calls API
class MyViewModel(private val api: ApiService) { ... }

// GOOD: UseCase layer
class GetUsersUseCase(private val repo: UserRepository) {
    suspend operator fun invoke() = repo.getUsers()
}
```
