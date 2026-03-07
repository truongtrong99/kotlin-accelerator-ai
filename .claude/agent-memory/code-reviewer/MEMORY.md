# Code Reviewer Agent Memory

## Project Conventions
- Route/Screen separation: Route creates ViewModel via `koinViewModel()`, Screen is stateless
- Navigation events via `MutableSharedFlow` collected in `LaunchedEffect(Unit)` with `collectLatest`
- UI state: `MutableStateFlow` in ViewModel, `collectAsStateWithLifecycle` in Route
- Other ViewModels use `SharingStarted.WhileSubscribed(5_000)` -- leaderboard uses raw `MutableStateFlow`
- Compose stability: `@Immutable` on `GameScreenUiState`, `@Stable` on `MenuDialogState` subtypes
- Design system prefix: `Qzds*` for reusable composables in `:ui-components`
- `LeaderboardRepository` registered as `single` in Koin (singleton scope)

## Common Issues Found
- Thread safety: in-memory cache vars need `@Volatile` or `AtomicReference` when written on IO, read on Main
- Concurrent coroutine launches: ViewModels should track `Job` to prevent parallel network calls
- Supabase queries: use server-side `limit()` and explicit `order()` instead of client-side `take()`
- Callback memoization in Route composables is inconsistently applied across the codebase

## Test Patterns
- MockK `relaxed = true` for repository/service mocks
- `StandardTestDispatcher` + `Dispatchers.setMain` for ViewModel tests
- Turbine `test {}` with `skipItems(1)` for Loading, then `advanceUntilIdle()` + `awaitItem()` for final state
- `expectMostRecentItem()` used when intermediate states are irrelevant
- Supabase Postgrest calls are hard to unit test -- test interface compliance + integration tests

## Report Output
- Path pattern: `plans/{plan-dir}/reports/code-reviewer-{date}-{time}-{slug}.md`
- Must create `reports/` directory if it doesn't exist
