# Navigation Pattern

Extracted from `feature/paywall/.../navigation/PaywallNavigation.kt`,
`core/.../navigation/Routes.kt`, and `core/.../navigation/FeatureNavigationRegistry.kt`.

## Rules

- Route data objects live in `:core` (`Routes.kt`) — `@Serializable data object {Feature}RouteData`
- Navigation provider lives in feature module — `{Feature}NavigationProvider : FeatureNavigationProvider`
- Use `composable<>` for full-screen routes, `dialog<>` for modal/overlay routes
- `FeatureNavigationCallbacks` supplies typed navigation actions
- After creating provider, register FQCN in `FeatureNavigationRegistry.KNOWN_NAVIGATION_PROVIDERS`

## Step 1 — Add Route Data to Core Routes.kt

File: `core/.../navigation/Routes.kt`

```kotlin
package com.creative.aiquiz.core.navigation

import kotlinx.serialization.Serializable

// Existing routes (do not remove):
@Serializable data object MenuRouteData
@Serializable data object GameRouteData
@Serializable data object PaywallRouteData

// ADD:
@Serializable data object {Feature}RouteData
```

## Step 2 — Navigation Provider (composable variant)

File: `feature/{feature}/.../navigation/{Feature}Navigation.kt`

```kotlin
package com.creative.aiquiz.feature.{feature}.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.core.navigation.*
import com.creative.aiquiz.feature.{feature}.screen.{Feature}Route

class {Feature}NavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar =
        object : FeatureNavigationRegistrar {
            override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
                composable<{Feature}RouteData> {
                    {Feature}Route(
                        modifier = Modifier.fillMaxSize(),
                        onNavigateBack = callbacks::navigateBack,
                    )
                }
            }
        }
}
```

## Step 2b — Navigation Provider (dialog variant)

Use for modal/overlay screens (e.g., paywall, confirmation):

```kotlin
import androidx.navigation.compose.dialog
import androidx.compose.ui.window.DialogProperties

class {Feature}NavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar =
        object : FeatureNavigationRegistrar {
            override fun NavGraphBuilder.registerComposable(callbacks: FeatureNavigationCallbacks) {
                dialog<{Feature}RouteData>(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false
                    )
                ) {
                    {Feature}Route(
                        onNavigateBack = callbacks::navigateBack,
                        modifier = Modifier.fillMaxWidth().wrapContentHeight()
                    )
                }
            }
        }
}
```

## Step 3 — Register in FeatureNavigationRegistry

File: `core/.../navigation/FeatureNavigationRegistry.kt`

```kotlin
private val KNOWN_NAVIGATION_PROVIDERS = listOf(
    "com.creative.aiquiz.feature.game.navigation.GameNavigationProvider",
    "com.creative.aiquiz.feature.menu.navigation.MenuNavigationProvider",
    "com.creative.aiquiz.feature.paywall.navigation.PaywallNavigationProvider",
    "com.creative.aiquiz.feature.{feature}.navigation.{Feature}NavigationProvider",  // ADD
)
```

## Available Navigation Callbacks

`FeatureNavigationCallbacks` provides:

```kotlin
callbacks.navigateToMenu()
callbacks.navigateToGame(category: String? = null, isPractice: Boolean = false)
callbacks.navigateToDailyGame()
callbacks.navigateToPaywall()
callbacks.navigateBack()
```

Pass as method references: `onNavigateBack = callbacks::navigateBack`
