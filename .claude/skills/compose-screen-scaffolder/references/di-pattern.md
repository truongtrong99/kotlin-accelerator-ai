# DI Pattern

Extracted from `feature/game/src/main/kotlin/.../di/GameFeatureModule.kt`
and `core/src/main/kotlin/.../di/FeatureRegistry.kt`.

## Rules

- Module variable is `internal val {feature}FeatureModule = module { ... }` (internal, not class)
- `viewModel { }` DSL for ViewModels — Koin 4 DSL from `org.koin.core.module.dsl`
- `factory { }` for stateful per-call objects (scoped to caller lifecycle)
- `single<Interface> { Impl(...) }` for app-wide singletons
- Use `get()` to resolve dependencies; `get(ScopeQualifier.FACTORY)` for factory-scoped CoroutineScope
- `FeatureModuleInitializer` wraps the module list — discovered at runtime via `FeatureRegistry`
- After creating the initializer class, register its FQCN in `FeatureRegistry.KNOWN_FEATURE_INITIALIZERS`

## Canonical Module File

```kotlin
package com.creative.aiquiz.feature.{feature}.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.{feature}.viewmodel.{Feature}ViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val {feature}FeatureModule = module {
    // Add factory/single bindings for feature-specific services here
    // factory { SomeFeatureService(get()) }

    viewModel {
        {Feature}ViewModel(
            dispatchers = get(),
            // pass other dependencies: get()
        )
    }
}

class {Feature}FeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf({feature}FeatureModule)
}
```

## ScopeQualifier Usage

```kotlin
import com.creative.aiquiz.core.di.ScopeQualifier

// Inject a factory-scoped CoroutineScope (caller owns cancellation):
factory { SomeManager(get(ScopeQualifier.FACTORY)) }

// Inject the singleton app-wide CoroutineScope:
single { SomeService(get(ScopeQualifier.SINGLETON)) }
```

## FeatureRegistry Registration

After creating `{Feature}FeatureInitializer`, add its FQCN to the known list in:
`core/src/main/kotlin/com/creative/aiquiz/core/di/FeatureRegistry.kt`

```kotlin
private val KNOWN_FEATURE_INITIALIZERS = listOf(
    "com.creative.aiquiz.feature.game.di.GameFeatureInitializer",
    // ... existing entries ...
    "com.creative.aiquiz.feature.{feature}.di.{Feature}FeatureInitializer",  // ADD THIS
)
```
