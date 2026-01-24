# DFM Dependency Constraints & Patterns Research

**Date**: 2026-01-24 | **Status**: Complete

## 1. Dependency Inversion Challenge

**Core Rule**: App module CANNOT depend on DFM. Reverse dependency prohibited.

**Solutions**:
- **Interface-based contracts**: DFM implements interfaces defined in app/core module
- **Service Locator**: DFM registers implementations at runtime; app retrieves via service locator
- **Dynamic class loading**: Use reflection to load DFM classes after installation (Context-based approach)
- **Shared domain module**: Place domain interfaces/models in `:core` or `:domain` module (not DFM)

**Key Constraint**: DFM must provide entry points (Factory/Provider interfaces) to app via service registration.

---

## 2. Koin DI in DFM Context

**Static Module Loading** (Base App):
```kotlin
startKoin {
  modules(appModule, coreModule, viewModelModule)
}
```

**Dynamic Module Registration** (DFM after install):
- Load DFM's Koin module dynamically: `loadModules(dfmModule)`
- Requires explicit module reference in DFM
- DFM module inherits app's Koin graph at runtime
- No reflection needed; pure Koin API

**Limitation**: Koin lacks native "lazy module loading" for cold-start DFM scenarios. Workaround: register stubs at app init, replace on install.

---

## 3. Navigation Between Features

**Navigation Patterns**:

1. **Deep Link Routing**: DFM navigates via Intent + URI scheme
   - App declares URI in manifest
   - DFM triggers: `startActivity(intent)`
   - Decoupled but requires manifest coordination

2. **Event/Callback Flow**:
   - DFM publishes event (Coroutine Flow, BroadcastReceiver)
   - App listens, triggers navigation
   - Loose coupling; supports async flows

3. **Registrar Interface**:
   - App defines: `interface FeatureRegistry { fun navigateTo(feature: String, args: Bundle) }`
   - DFM implements at module load time
   - App calls via registry: `registry.navigateTo("feature_x", data)`
   - Type-safe, compile-time checked

---

## 4. Common Pitfalls

### **Pitfall #1: Domain in DFM**
- **Problem**: Domain layer in DFM creates circular dependency risk when other features need shared domain
- **Fix**: Extract shared domain to `:core` or `:domain` module (not DFM)
- **Rule**: Domain = shared, isolated from frameworks; DFM = delivery mechanism only

### **Pitfall #2: Direct Feature-to-Feature Deps**
- **Problem**: Feature A imports Feature B → tight coupling, breaks modularity
- **Fix**: Route through app module via registrar or service locator
- **Impact**: Defeats DFM's independent delivery guarantee

### **Pitfall #3: Hilt on DFM** (Still Problematic)
- **Status**: Hilt cannot inject into DFM modules directly
- **Workaround**: Use Dagger or Koin; register DFM bindings at runtime
- **Cost**: Additional boilerplate; loss of annotation-based magic

### **Pitfall #4: Dependency Explosion**
- **Problem**: Each DFM depends on N transitive deps → APK bloat
- **Fix**: Enforce `:core` as single dependency point; audit transitive closure
- **Tool**: ArchUnit or custom lint rules to enforce layer imports

---

## 5. Best Practice Architecture

```
:app (base)
  ↓ depends on
:core (interfaces, models, DI stubs)
  ↓
:feature-x (DFM)
  ├── domain/ (interfaces only, shared via :core)
  ├── data/ (repos)
  ├── ui/ (composables)
  └── KoinModule.kt (registered at runtime)
```

**Key Rules**:
- `:core` has NO dependencies on features
- Features depend ONLY on `:core`
- Domain logic shared via `:core` interfaces
- DFM entry point = Factory/Provider registered in Koin

---

## Summary Table

| Aspect | Constraint | Solution |
|--------|-----------|----------|
| App → DFM dependency | FORBIDDEN | Invert: DFM registers with app |
| DFM navigation | Decoupled req'd | Registrar interface or deep links |
| Koin in DFM | No native lazy load | Manual module loading on install |
| Shared domain | Circular risk | Place in `:core`, not DFM |
| Feature cross-talk | Prohibited | Route via registrar; no direct imports |

---

## Unresolved Questions

1. Does your current DFM have domain layer OR is it in `:core`?
2. Navigation approach: registrar, deep links, or events?
3. Koin module initialization timing: eager or lazy on DFM install?

---

## Sources
- [Android Developers: Common Modularization Patterns](https://developer.android.com/topic/modularization/patterns)
- [Patterns for Accessing Code from Dynamic Feature Modules](https://medium.com/androiddevelopers/patterns-for-accessing-code-from-dynamic-feature-modules-7e5dca6f9123)
- [Koin DI Framework](https://insert-koin.io/)
- [Service Locator Pattern for Android](https://medium.com/@austin17ng/service-locator-pattern-an-alternative-solution-for-dependency-injection-in-android-c16566f13afb)
- [Clean Architecture with DFM & Dagger2](https://pedrookawa.medium.com/clean-architecture-with-dynamic-features-and-hilt-dagger2-pt-1-d1be41a44b12)
