# Navigation Pattern

Extracted from `feature/game/src/main/kotlin/.../navigation/GameNavigation.kt`,
`core/src/main/kotlin/.../navigation/Routes.kt`,
and `core/src/main/kotlin/.../navigation/FeatureNavigationRegistry.kt`.

## Rules

- Route data objects live in `:core` (`Routes.kt`) — `@Serializable data object {Feature}RouteData`
- Navigation provider lives in the feature module — `class {Feature}NavigationProvider : FeatureNavigationProvider`
- Provider wires the route type to the Route composable via `composable<{Feature}RouteData> { }`
- `FeatureNavigationCallbacks` supplies typed navigation actions — use `callbacks::navigateBack` etc.
- After creating the provider, register its FQCN in `FeatureNavigationRegistry.KNOWN_NAVIGATION_PROVIDERS`

## Step 1 — Add Route Data to Core Routes.kt

File: `core/src/main/kotlin/com/creative/aiquiz/core/navigation/Routes.kt`

```kotlin
package com.creative.aiquiz.core.navigation

import kotlinx.serialization.Serializable

// Existing routes (do not remove):
@Serializable data object MenuRouteData
@Serializable data object GameRouteData
@Serializable data object LeaderboardRouteData
@Serializable data object SettingsRouteData

// ADD your new route:
@Serializable data object {Feature}RouteData
```

## Step 2 — Navigation Provider in Feature Module

File: `feature/{feature}/src/main/kotlin/com/creative/aiquiz/feature/{feature}/navigation/{Feature}Navigation.kt`

```kotlin
package com.creative.aiquiz.feature.{feature}.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistrar
import com.creative.aiquiz.core.navigation.{Feature}RouteData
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

## Step 3 — Register in FeatureNavigationRegistry

File: `core/src/main/kotlin/com/creative/aiquiz/core/navigation/FeatureNavigationRegistry.kt`

```kotlin
private val KNOWN_NAVIGATION_PROVIDERS = listOf(
    "com.creative.aiquiz.feature.game.navigation.GameNavigationProvider",
    // ... existing entries ...
    "com.creative.aiquiz.feature.{feature}.navigation.{Feature}NavigationProvider",  // ADD THIS
)
```

## Available Navigation Callbacks

`FeatureNavigationCallbacks` provides these typed actions (no string routes):

```kotlin
callbacks.navigateToMenu()
callbacks.navigateToGame()
callbacks.navigateToLeaderboard()
callbacks.navigateToSettings()
callbacks.navigateBack()
```

Pass as method references to Route composable:
```kotlin
onNavigateBack = callbacks::navigateBack
onNavigateToMenu = callbacks::navigateToMenu
```
