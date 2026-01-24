# Research: Domain Module Architecture in Dynamic Feature Modules

**Author**: Researcher Agent | **Date**: 2026-01-24 | **Status**: Complete

---

## Executive Summary

Domain layers in DFM apps should **NOT be dynamic features**. Instead, use a **shared library module** structure where domain is stateless, reusable, and feature-agnostic. Play Feature Delivery constraints prevent tight coupling; dependency injection frameworks bridge the gap.

---

## 1. Domain Layer Placement: Library vs Dynamic Feature

### Recommendation: Shared Library Module

**Domain should be a regular Kotlin/Android library module**, not a dynamic feature.

**Reasoning**:
- Domain layer contains business logic & use cases independent of any single feature
- DFM are feature-specific; domain is cross-feature by nature
- Play Feature Delivery doesn't restrict library dependencies (only feature-to-feature)
- Use cases are typically injected into multiple features' ViewModels
- Faster compilation (libraries are optional layers, not feature deliverables)

**Pattern**:
```
base/ (app module)
├── domain/ (Kotlin library)
│   ├── usecase/
│   ├── model/
│   └── repository/ (interfaces only)
├── data/ (library)
└── feature-X/ (dynamic feature)
    ├── ui/
    └── viewmodel/
```

---

## 2. Dependency Direction & Constraints

### Dependency Flow (Strict)

```
Feature Module
    ↓ depends on
Shared Data Module (repositories)
    ↓ depends on
Shared Domain Module (use cases, interfaces)
    ↓ depends on
Shared Core Module (utilities)
```

### Play Feature Delivery Constraints

- **DFM ⟷ DFM**: No direct static access; use reflection or DI
- **DFM → Base Module**: Allowed (base is always present)
- **DFM → Library Modules**: Allowed (libraries resolve at runtime)
- **Feature Module Count**: 50+ modules cause performance issues; recommend ≤10 removable features

**Key Rule**: Pass primitive IDs (strings, ints) between features, not objects. Let each feature load resources via shared domain/data layers.

---

## 3. Industry Patterns (Now in Android)

### Google's Approach

**Now in Android** (reference implementation) uses:
- **domain/** (library): Use cases combining data from multiple repositories
- **data/** (library): Repositories implementing domain interfaces
- **feature-*** (libraries or dynamic): UI/ViewModels for screens
- **core/** (library): Shared utilities, networking, DI

**Example: GetUserNewsResourcesUseCase**
```kotlin
// In domain layer
class GetUserNewsResourcesUseCase(
    newsRepository: NewsRepository,
    userRepository: UserRepository
) {
    operator fun invoke(): Flow<List<UserNewsResource>> {
        return combine(
            newsRepository.getNewsResources(),
            userRepository.getUserData()
        ) { news, user ->
            // Transform & combine logic here
        }
    }
}

// Injected into multiple feature ViewModels
class NewsViewModel(getUserNewsResourcesUseCase: GetUserNewsResourcesUseCase) {
    val news = getUserNewsResourcesUseCase()
}
```

### Dependency Inversion Pattern

For maximum modularity, define interfaces in base/shared modules and implementations in features:

```gradle
// In base module (always present)
interface PaymentProcessor

// In feature module (dynamic or optional)
class StripePaymentProcessor : PaymentProcessor

// Retrieve via DI (Koin/Dagger)
val processor = inject<PaymentProcessor>()
```

---

## 4. Google's Official Recommendations

### Common Modularization Patterns

**Key Findings** from [Android Developers Documentation](https://developer.android.com/topic/modularization/patterns):

1. **High cohesion, low coupling**: Modules independent; changes isolated
2. **Expose minimal APIs**: Use `internal` scope; hide implementation
3. **Domain layer is optional**: Only add when logic is complex or reused
4. **Use cases must be**:
   - Main-safe (callable from UI thread)
   - Stateless (no mutable data)
   - Single responsibility
   - Injectable via DI

### Domain Layer Benefits

From [Domain Layer Guide](https://developer.android.com/topic/architecture/domain-layer):
- Centralizes reused business logic
- Improves testability (test in isolation)
- Enhances readability (abstracts complexity)
- Prevents code duplication

---

## 5. Implementation Architecture (Recommended)

### Module Structure

```
project/
├── app/ (base, always downloaded)
├── core/ (library)
│   ├── datastore/
│   ├── networking/
│   └── di/
├── domain/ (library) ← SHARED DOMAIN
│   ├── usecase/
│   │   ├── game/
│   │   ├── auth/
│   │   └── user/
│   ├── model/
│   └── repository/ (interfaces)
├── data/ (library)
│   ├── impl/
│   └── datasource/
├── feature-auth/ (dynamic)
├── feature-game/ (dynamic)
└── feature-leaderboard/ (dynamic)
```

### DI Setup

```kotlin
// In core/di/AppModule.kt
val coreModule = module {
    single { UserRepository(get()) }
    factory { AuthUseCase(get()) }
    factory { GetGameUseCase(get()) }
}

// Features inject use cases
class GameViewModel(getGameUseCase: GetGameUseCase) : ViewModel()
```

---

## 6. Critical Patterns for ai-quiz

Based on codebase analysis:

1. **Keep domain stateless**: Use cases should not modify session state directly
2. **Move biz/* logic**: Many business classes should migrate to domain layer for reusability
3. **Feature isolation**: Each dynamic feature (auth, game, leaderboard) injects domain use cases, not vice versa
4. **Data layer bridges**: Repositories in data/ layer implement domain interfaces
5. **No feature-to-feature deps**: Pass data via navigation args (IDs only), let features fetch from shared data/domain

---

## Unresolved Questions

- Should `CurrentGameSession` be in domain or data layer? (Currently in biz/)
- How many use cases before domain layer becomes too large? (Suggest use package structure)
- Migration strategy: Move existing biz/* managers into domain incrementally?

---

## References

- [Android: Domain Layer Architecture](https://developer.android.com/topic/architecture/domain-layer)
- [Android: Common Modularization Patterns](https://developer.android.com/topic/modularization/patterns)
- [Android: Play Feature Delivery Overview](https://developer.android.com/guide/playcore/feature-delivery)
- [Kodeco: Real-World Android - Domain Layer](https://www.kodeco.com/books/real-world-android-by-tutorials/v1.0/chapters/3-domain-layer)
- [ASOS Tech: Clean Architecture Understanding Domain Layer](https://medium.com/asos-techblog/android-clean-architecture-understanding-the-domain-layer-28bf81d83ef7)
- [Now in Android: Adding a Domain Layer](https://medium.com/androiddevelopers/adding-a-domain-layer-bc5a708a96da)
