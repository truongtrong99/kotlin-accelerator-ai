# Kotlin Composable Technical Review Checklist

## 1. Recomposition & Stability

### Parameter Stability
- [ ] No `List<T>`, `Set<T>`, `Map<K,V>` without `@Immutable`/`@Stable` or kotlinx.collections.immutable
- [ ] Data classes have only `val` properties (no `var`, no mutable collections)
- [ ] Function parameters don't capture unstable references
- [ ] Custom classes used as parameters are annotated with `@Stable` or `@Immutable`

### Lambda Stability
- [ ] No inline lambda creation in composable body that's passed to child
- [ ] Lambda callbacks passed from parent, not created in-place
- [ ] Method references used where possible (`viewModel::handleAction`)

## 2. State Management

### State Collection
- [ ] `collectAsStateWithLifecycle()` used, NOT `collectAsState()`
- [ ] State collected in Route/integration layer, not Screen
- [ ] `by` delegation used for state (`val state by ...`)

### State Creation
- [ ] `mutableStateOf()` always inside `remember {}`
- [ ] `rememberSaveable` used for user input that should survive process death
- [ ] State keys in `remember(key)` include all dependencies

### State Reading
- [ ] State properties read only when needed (late read = fewer recompositions)
- [ ] Derived state uses `derivedStateOf` for computed values
- [ ] No unnecessary state destructuring

## 3. Side Effects

### LaunchedEffect
- [ ] Keys are correct (include all dependencies, exclude stable references)
- [ ] `Unit` key used only for one-time effects on enter
- [ ] No blocking operations without proper coroutine handling

### DisposableEffect
- [ ] `onDispose` block always present
- [ ] Resources properly cleaned up (listeners, callbacks, subscriptions)
- [ ] Keys trigger re-registration when dependencies change

### Other Effects
- [ ] `SideEffect` used only for non-suspend code that must run after composition
- [ ] `rememberCoroutineScope()` scope only used in callbacks, never in composition
- [ ] No side effects outside effect handlers

## 4. Memory Leaks

### Context Handling
- [ ] `applicationContext` used for objects that outlive Activity
- [ ] Activity context not stored in `remember {}` for long-lived objects
- [ ] No context captured in lambdas stored beyond composition lifecycle

### Lifecycle Awareness
- [ ] Coroutines cancelled when composable leaves composition
- [ ] Callbacks unregistered in `DisposableEffect.onDispose`
- [ ] No strong references to Activity/Fragment in ViewModels

## 5. LazyList (LazyColumn/LazyRow)

### Keys
- [ ] `key` parameter provided for all `items()` and `item()` calls
- [ ] Keys are unique and stable (database IDs, UUIDs, NOT index)
- [ ] Keys don't change unless item identity changes

### Performance
- [ ] Item composables are lightweight
- [ ] Heavy computations in items wrapped in `remember`
- [ ] `contentType` specified when items have different types

## 6. Modifier Chain

### Propagation
- [ ] `modifier: Modifier = Modifier` parameter exists
- [ ] Modifier applied to root composable
- [ ] Modifier is first/early parameter in signature

### Ordering
- [ ] `clickable`/`toggleable` after sizing for correct touch area
- [ ] `padding` position matches intent (inside vs outside)
- [ ] No modifier creation in composable body without remember

## 7. Remember & Computation

### Remember Usage
- [ ] Expensive computations wrapped in `remember(keys) {}`
- [ ] Object allocations (formatters, parsers) in `remember`
- [ ] Keys include all inputs that affect computation

### Derived State
- [ ] Computed state from other state uses `derivedStateOf`
- [ ] Multiple state reads for single computation use `derivedStateOf`
- [ ] `snapshotFlow` used when converting Compose state to Flow

## 8. Accessibility

### Semantics
- [ ] Interactive elements have `contentDescription`
- [ ] Decorative images use `contentDescription = null`
- [ ] Custom components merge semantics appropriately

### Touch Targets
- [ ] Clickable areas are at least 48dp
- [ ] `minimumInteractiveComponentSize()` modifier used where needed

### Screen Readers
- [ ] Meaningful traversal order
- [ ] State changes announced (`LiveRegion`)
- [ ] Heading hierarchy correct (`heading()` semantics)

## 9. Architecture

### Route/Screen Separation
- [ ] Route handles: ViewModel injection, state collection, navigation
- [ ] Screen is pure UI: no ViewModel, accepts state + lambdas
- [ ] Events collected in `LaunchedEffect(Unit)` in Route
- [ ] Navigation happens via callbacks, not direct calls in Screen

### State Flow
- [ ] Unidirectional data flow (state down, events up)
- [ ] Single source of truth for each piece of state
- [ ] UI state is immutable data class

## 10. Preview

### Coverage
- [ ] `@Preview` exists for composable
- [ ] Loading, error, success states all previewed
- [ ] Edge cases previewed (empty list, long text, etc.)

### Quality
- [ ] Realistic sample data used
- [ ] No network/database calls in preview
- [ ] Multiple configurations tested (dark mode, font scale, RTL)

## Severity Reference

| Level | Use When |
|-------|----------|
| **CRITICAL** | Will cause bugs, crashes, memory leaks, data loss |
| **HIGH** | Measurable performance impact, architectural violation |
| **MEDIUM** | Suboptimal pattern, scales poorly |
| **LOW** | Convention, readability, minor improvement |
