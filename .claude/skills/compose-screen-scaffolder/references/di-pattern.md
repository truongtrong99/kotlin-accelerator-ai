# DI Pattern

Extracted from `feature/paywall/.../di/PaywallFeatureModule.kt` and `core/.../di/FeatureRegistry.kt`.

## Rules

- Module variable: `internal val {feature}FeatureModule = module { ... }` (internal, not class)
- Use Koin 4 shorthand `viewModelOf(::{Feature}ViewModel)` — NOT verbose `viewModel { Constructor(get()) }`
- `factory { }` for stateful per-call objects
- `single<Interface> { Impl(...) }` for app-wide singletons
- `FeatureModuleInitializer` wraps the module list — discovered at runtime via `FeatureRegistry`
- After creating the initializer, register FQCN in `FeatureRegistry.KNOWN_FEATURE_INITIALIZERS`

## Canonical Module File

```kotlin
package com.creative.aiquiz.feature.{feature}.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.{feature}.viewmodel.{Feature}ViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val {feature}FeatureModule = module {
    // factory { SomeFeatureService(get()) }
    viewModelOf(::{Feature}ViewModel)
}

class {Feature}FeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf({feature}FeatureModule)
}
```

## ScopeQualifier Usage

```kotlin
import com.creative.aiquiz.core.di.ScopeQualifier

// Factory-scoped CoroutineScope (caller owns cancellation):
factory { SomeManager(get(ScopeQualifier.FACTORY)) }

// Singleton app-wide CoroutineScope:
single { SomeService(get(ScopeQualifier.SINGLETON)) }
```

## FeatureRegistry Registration

Add FQCN to `core/.../di/FeatureRegistry.kt`:

```kotlin
private val KNOWN_FEATURE_INITIALIZERS = listOf(
    "com.creative.aiquiz.feature.game.di.GameFeatureInitializer",
    "com.creative.aiquiz.feature.menu.di.MenuFeatureInitializer",
    "com.creative.aiquiz.feature.paywall.di.PaywallFeatureInitializer",
    "com.creative.aiquiz.feature.{feature}.di.{Feature}FeatureInitializer",  // ADD
)
```
