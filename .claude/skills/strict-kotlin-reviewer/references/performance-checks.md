# Performance Checks

## Compose Stability Issues

### Unstable Parameters (Major)
```kotlin
// BAD: List is unstable
@Composable fun ItemList(items: List<Item>) { ... }

// GOOD: Use immutable collections
@Composable fun ItemList(items: ImmutableList<Item>) { ... }
```

### Missing Remember (Major)
```kotlin
// BAD: Recalculated every recomposition
@Composable fun Screen() {
    val formatter = DateTimeFormatter.ofPattern("dd/MM")
}

// GOOD: Remember expensive operations
@Composable fun Screen() {
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM") }
}
```

### LazyColumn Keys (Minor)
```kotlin
// BAD: Default index keys
items(list) { item -> ItemCard(item) }

// GOOD: Stable unique keys
items(list, key = { it.id }) { item -> ItemCard(item) }
```

## Memory Leaks

### Unscoped Coroutines (Critical)
```kotlin
// BAD: Coroutine outlives lifecycle
CoroutineScope(Dispatchers.IO).launch { ... }

// GOOD: Lifecycle-scoped
viewLifecycleOwner.lifecycleScope.launch { ... }
```

### Fragment View References (Major)
```kotlin
// BAD: View leak
private var binding: MyBinding? = null

// GOOD: Clear in onDestroyView
override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
}
```

### Unregistered Listeners (Major)
```kotlin
// BAD: Listener never removed
override fun onStart() { manager.register(listener) }

// GOOD: Register/unregister pair
override fun onStop() { manager.unregister(listener) }
```

## Collection Inefficiencies

### String Concatenation (Minor)
```kotlin
// BAD: O(n²) string operations
var result = ""
for (item in items) { result += item.name }

// GOOD: StringBuilder or joinToString
val result = items.joinToString(", ") { it.name }
```

### O(n) Lookup in Loop (Minor)
```kotlin
// BAD: O(n²) complexity
items.forEach { if (otherList.contains(it.id)) { ... } }

// GOOD: O(n) with Set
val otherSet = otherList.toSet()
items.forEach { if (it.id in otherSet) { ... } }
```
