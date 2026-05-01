# Logic Checks

## Coroutine Antipatterns

### GlobalScope (Critical)
```kotlin
// BAD: Uncontrolled lifecycle
GlobalScope.launch { fetchData() }

// GOOD: Scoped coroutines
viewModelScope.launch { fetchData() }
```

### Missing Error Handlers (Major)
```kotlin
// BAD: Uncaught exceptions crash app
viewModelScope.launch { api.fetch() }

// GOOD: Exception handling
viewModelScope.launch {
    try { api.fetch() }
    catch (e: Exception) { _error.value = e.message }
}
```

### Async Without Await (Major)
```kotlin
// BAD: Result ignored
async { saveData() }

// GOOD: Use launch or await
launch { saveData() }
val result = async { compute() }.await()
```

## Null Safety Violations

### Force Unwrapping (Major)
```kotlin
// BAD: Crash risk
val name = user!!.name

// GOOD: Safe handling
val name = user?.name ?: "Unknown"
```

### Unchecked Cast (Major)
```kotlin
// BAD: ClassCastException
val user = obj as User

// GOOD: Safe cast
val user = obj as? User ?: return
```

### Unsafe Collection Access (Major)
```kotlin
// BAD: IndexOutOfBounds
val first = list[0]

// GOOD: Safe access
val first = list.firstOrNull()
```

## Race Conditions

### Unprotected Shared State (Critical)
```kotlin
// BAD: Race condition
var counter = 0
launch { counter++ }

// GOOD: Thread-safe
val counter = AtomicInteger(0)
launch { counter.incrementAndGet() }
```

### Conflicting State Sources (Major)
```kotlin
// BAD: Two sources of truth
var items = listOf<Item>()
val itemsFlow = MutableStateFlow<List<Item>>(emptyList())

// GOOD: Single source
private val _items = MutableStateFlow<List<Item>>(emptyList())
val items = _items.asStateFlow()
```

### Non-Thread-Safe Collections (Major)
```kotlin
// BAD: Concurrent modification
val list = mutableListOf<Item>()
coroutines.forEach { launch { list.add(item) } }

// GOOD: Thread-safe
val list = Collections.synchronizedList(mutableListOf<Item>())
```
