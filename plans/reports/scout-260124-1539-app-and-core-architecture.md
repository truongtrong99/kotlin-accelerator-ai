# App & Core Module Architecture Summary

**Scout Report** | Generated: 2026-01-24

---

## 1. Module Overview

### App Module (`app/src/main/java/`)
**Size**: ~754 LOC across 15 files  
**Responsibility**: Entry point, navigation, notifications, splash screen  
**Key Pattern**: Modular app with dynamic feature loading

### Core Module (`core/src/main/kotlin/`)
**Size**: ~263 LOC across 14 files  
**Responsibility**: Cross-cutting concerns, DI infrastructure, navigation contracts, dispatchers

---

## 2. Package Structure & File Organization

### App Module Layout
```
app/src/main/java/com/creative/aiquiz/
├── LauncherActivity.kt              # Android entry point
├── App.kt                           # Application class, Koin init
├── AppContent.kt                    # Root Compose container
├── di/
│   └── AppModule.kt                 # ViewModels, notification DI
├── notification/
│   ├── DailyQuizWorker.kt           # WorkManager task (30 min or daily)
│   ├── DailyNotificationScheduler.kt # Schedules periodic work
│   ├── NotificationChannelManager.kt # Android 8+ channel setup
│   └── NotificationPermissionHandler.kt
├── ui/
│   ├── launcher/
│   │   ├── AppSplashLogo.kt         # Splash logo component
│   │   └── splash/
│   │       ├── SplashNavigationEvent.kt
│   │       ├── SplashRoute.kt       # Route integration (Koin ViewModel)
│   │       ├── SplashScreen.kt      # UI composable
│   │       └── SplashViewModel.kt   # Splash state/logic
│   └── navigation/
│       ├── AppNavHost.kt            # Main NavHost with feature discovery
│       └── SplashNavigation.kt      # Splash route builder
└── theme/                           # (imported, not in app module)
```

### Core Module Layout
```
core/src/main/kotlin/com/creative/aiquiz/core/
├── di/
│   ├── CoreModule.kt                # Dispatcher, CoroutineScope provision
│   ├── FeatureRegistry.kt           # Feature module discovery
│   └── FeatureModuleInitializer.kt  # Interface for feature DI
├── navigation/
│   ├── FeatureNavigationRegistry.kt # Navigation provider discovery
│   ├── Routes.kt                    # Route data objects (serializable)
│   └── [Navigation interfaces]
├── dispatchers/
│   ├── QzDispatchers.kt             # Interface (io, main)
│   └── QzDispatchersImpl.kt          # Coroutine dispatcher impl
├── usecase/
│   ├── UseCase.kt                   # Base suspend function
│   └── FlowUseCase.kt               # Base Flow-based usecase
├── util/
│   ├── DeviceIdProvider.kt          # Android ID retrieval
│   └── NumberFormatting.kt          # Currency formatting extension
└── ui/
    └── BadgeType.kt                 # Achievement badge types enum
```

---

## 3. Key Classes & Responsibilities

### App Module

#### **LauncherActivity** (`LauncherActivity.kt`)
- **Role**: Single-activity entry point for Compose navigation
- **Lifecycle**:
  - `onCreate()`: Install splash screen, enable edge-to-edge, set Compose content
  - `onResume()`: Cancel scheduled notifications (user in app)
  - `onPause()`: Schedule notification if enabled + permitted
- **Dependencies**: Injected `NotificationScheduler`, `LocalDataManager`
- **Key Pattern**: Notification management on lifecycle events

#### **App** (`App.kt`)
- **Role**: Application singleton, Koin DI bootstrap
- **Startup Sequence**:
  1. Initialize Timber logging
  2. Start Koin with base modules
  3. Discover & load feature modules via `FeatureRegistry.discoverFeatureModules()`
  4. Create notification channels
- **Modules Loaded**:
  - `coreModule` → Core infrastructure
  - `dataModule` → Repositories, services
  - `domainModule` → Managers, use cases
  - `viewModelModule` → Splash ViewModel
  - `notificationModule` → WorkManager, notification services
  - **Dynamic features**: Game, Menu, Leaderboard, Settings
- **Key Pattern**: Manual class loading for feature modules (hardcoded class names)

#### **AppContent** (`AppContent.kt`)
- **Role**: Root composable wrapper
- **Dependency**: Wraps `AppNavHost` with nav controller
- **Size**: 14 LOC (minimal)

#### **AppNavHost** (`ui/navigation/AppNavHost.kt`)
- **Role**: Main navigation graph orchestrator
- **Responsibilities**:
  - Discover feature navigation providers via `FeatureNavigationRegistry`
  - Create `FeatureNavigationCallbacks` for cross-feature navigation
  - Register splash route
  - Register all discovered feature routes dynamically
- **Navigation Callbacks** (standard 5):
  - `navigateToMenu()`, `navigateToGame()`, `navigateToLeaderboard()`, `navigateToSettings()`, `navigateBack()`
- **Key Pattern**: Dynamic route registration with navigation callbacks injection

#### **SplashRoute/ViewModel** (`ui/launcher/splash/`)
- **SplashRoute**: Route integration layer
  - Creates ViewModel via `koinViewModel<SplashViewModel>()`
  - Subscribes to `navigationEvent` flow
  - Passes UI state to composable
- **SplashViewModel**: State management
  - `loadingProgress: StateFlow<Float>` → Loading bar value
  - `navigationEvent: SharedFlow<SplashNavigationEvent>` → Navigation triggers
- **Key Pattern**: Route pattern with ViewModel created inside Route (not passed as param)

#### **DailyNotificationScheduler** (`notification/DailyNotificationScheduler.kt`)
- **Role**: Schedules daily quiz notifications via WorkManager
- **Key Methods**:
  - `scheduleDaily()`: Enqueues periodic work with initial delay
  - `cancel()`: Cancels scheduled work
  - `calculateDelayToTargetTime()`: Targets 20:00 (8 PM) daily
- **Debug Override**: `BuildConfig.NOTIFICATION_INITIAL_DELAY_MS` for testing
- **Lifecycle**: Scheduled on app pause, cancelled on resume

#### **DailyQuizWorker** (`notification/DailyQuizWorker.kt`)
- **Role**: Executes background task via WorkManager
- **Trigger**: At target time or debug interval (30s)
- **Responsibility**: Prepare + show notification (implementation in file)

#### **AppModule** (`di/AppModule.kt`)
- **ViewModels Declared**:
  - `SplashViewModel` (current)
  - Game, Menu, Settings ViewModels moved to feature modules
- **Notification DI**:
  - `workerOf(::DailyQuizWorker)` → WorkManager factory
  - `single<NotificationScheduler>` → DailyNotificationScheduler impl
  - `single<NotificationPermissionChecker>` → Platform permission check

---

### Core Module

#### **CoreModule** (`di/CoreModule.kt`)
- **Definitions**:
  - `factory<CoroutineScope>` → Creates scopes with `SupervisorJob() + Dispatchers.Main`
  - `single<QzDispatchers>` → Singleton dispatcher abstraction
- **Size**: 13 LOC (minimal, intentional)
- **Rationale**: Provides testable, injectable coroutine infrastructure

#### **FeatureRegistry** (`di/FeatureRegistry.kt`)
- **Role**: Central discovery mechanism for dynamic features
- **Discovery Method**: Manual class loading via hardcoded class names
- **Known Features**:
  ```
  - com.creative.aiquiz.feature.game.di.GameFeatureInitializer
  - com.creative.aiquiz.feature.menu.di.MenuFeatureInitializer
  - com.creative.aiquiz.feature.leaderboard.di.LeaderboardFeatureInitializer
  - com.creative.aiquiz.feature.settings.di.SettingsFeatureInitializer
  ```
- **Behavior**: 
  - Attempts to load each class via reflection
  - Gracefully logs & skips missing modules (ClassNotFoundException)
  - Logs errors for failed instantiation
  - Collects all Koin modules into single list
- **Error Handling**: Non-fatal (missing modules don't crash app)

#### **FeatureModuleInitializer** (`di/FeatureModuleInitializer.kt`)
- **Role**: Contract for feature modules to provide Koin modules
- **Interface**:
  ```kotlin
  interface FeatureModuleInitializer {
      val koinModules: List<Module>
  }
  ```
- **Pattern**: Enables clean dependency declaration without app-module coupling

#### **FeatureNavigationRegistry** (`navigation/FeatureNavigationRegistry.kt`)
- **Role**: Discovers and registers feature navigation composables
- **Parallel to DI**: Similar manual class loading for navigation
- **Known Providers**:
  ```
  - com.creative.aiquiz.feature.game.navigation.GameNavigationProvider
  - com.creative.aiquiz.feature.menu.navigation.MenuNavigationProvider
  - com.creative.aiquiz.feature.leaderboard.navigation.LeaderboardNavigationProvider
  - com.creative.aiquiz.feature.settings.navigation.SettingsNavigationProvider
  ```
- **Interfaces Defined**:
  - `FeatureNavigationRegistrar`: Composes routes into NavGraphBuilder
  - `FeatureNavigationProvider`: Supplies registrar instance
  - `FeatureNavigationCallbacks`: Standard 5 navigation methods

#### **Routes** (`navigation/Routes.kt`)
- **Role**: Central route data object definitions (serializable)
- **Route Objects**:
  ```kotlin
  @Serializable data object MenuRouteData
  @Serializable data object GameRouteData
  @Serializable data object LeaderboardRouteData
  @Serializable data object SettingsRouteData
  ```
- **Pattern**: Type-safe navigation with kotlinx.serialization
- **Note**: Splash route defined in app module (`SplashRouteData`)

#### **QzDispatchers** (`dispatchers/QzDispatchers.kt`)
- **Role**: Abstraction for coroutine dispatchers (testability)
- **Interface**:
  ```kotlin
  interface QzDispatchers {
      val io: CoroutineDispatcher
      val main: CoroutineDispatcher
  }
  ```
- **Pattern**: Enables mock dispatchers in tests

#### **QzDispatchersImpl** (`dispatchers/QzDispatchersImpl.kt`)
- **Implementation**: Maps to standard Kotlin coroutines
  - `io` → `Dispatchers.IO`
  - `main` → `Dispatchers.Main`

#### **UseCase / FlowUseCase** (`usecase/`)
- **UseCase**: Base for suspend functions
  ```kotlin
  abstract suspend operator fun invoke(input: Input): Output
  ```
- **FlowUseCase**: Base for Flow-based operations
  ```kotlin
  abstract operator fun invoke(input: Input): Flow<Output>
  ```
- **Pattern**: Clean architecture abstraction for business logic

#### **Utility Extensions**
- **DeviceIdProvider**: Retrieves Android device ID via Settings.Secure
- **NumberFormatting**: `toMoneyDisplay()` extension for currency formatting
- **BadgeType**: Enum for achievement badge styles (NORMAL, MINOR, MAJOR, ULTIMATE)

---

## 4. DI Configuration (Koin Setup)

### Initialization Sequence

```
LauncherActivity.onCreate()
  ↓
App.onCreate()
  ↓
startKoin {
  - Load base modules (sequential order matters):
    1. coreModule          ← Dispatchers, CoroutineScope
    2. dataModule          ← Repos, Supabase client
    3. domainModule        ← Managers, services
    4. viewModelModule     ← Splash ViewModel + Workers
    5. notificationModule  ← Scheduler, permission checker
    
  - Discover feature modules:
    FeatureRegistry.discoverFeatureModules()
      → Reflection-load Game, Menu, Leaderboard, Settings initializers
      → Each returns List<Module> (ViewModels, Repos, Managers)
}

NotificationChannelManager.createChannels()
```

### Module Dependencies

```
┌─────────────────────────────────────────────────┐
│           App Module (entry point)              │
├─────────────────────────────────────────────────┤
│ Depends on: coreModule, dataModule, domainModule│
│ Provides: LauncherActivity, AppContent, routing │
└─────────────────────────────────────────────────┘
                        ↑
┌─────────────────────────────────────────────────┐
│      coreModule (Infrastructure)                │
├─────────────────────────────────────────────────┤
│ Provides: QzDispatchers, CoroutineScope         │
│ No external deps                                │
└─────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────┐
│ Feature Modules (game, menu, leaderboard, etc)  │
├─────────────────────────────────────────────────┤
│ Depend on: coreModule, dataModule, domainModule │
│ Discovered via: FeatureRegistry                 │
│ Provide: ViewModels, Composables, Use Cases     │
└─────────────────────────────────────────────────┘
```

---

## 5. Navigation Setup

### Architecture: Multi-Layer Navigation Pattern

#### **Layer 1: App NavHost** (Orchestrator)
- **Location**: `AppNavHost.kt`
- **Role**: Master route registry
- **Discovery**: Dynamic feature navigation providers
- **Callbacks**: Provides standard 5 navigation methods to features

#### **Layer 2: Feature Navigation Providers**
- **Pattern**: Each feature implements `FeatureNavigationProvider`
- **Interface**:
  ```kotlin
  interface FeatureNavigationProvider {
      val featureNavigationRegistrar: FeatureNavigationRegistrar
  }
  ```
- **Responsibility**: Expose `registerComposable()` for route registration

#### **Layer 3: Route Integration** (Route Pattern)
- **File Pattern**: `[Feature]Route.kt`
- **Example**: `SplashRoute.kt`
- **Responsibilities**:
  1. Create ViewModel via `koinViewModel<VM>()`
  2. Attach lifecycle observers (LaunchedEffect, collectAsStateWithLifecycle)
  3. Pass state to composable
  4. Trigger navigation callbacks on events
- **Key Pattern**: ViewModel created INSIDE Route, not passed as parameter

#### **Route Data Objects**
```kotlin
@Serializable
data object MenuRouteData       // app.menu
@Serializable
data object GameRouteData       // app.game
@Serializable
data object LeaderboardRouteData // app.leaderboard
@Serializable
data object SettingsRouteData   // app.settings
```

#### **Navigation Flow Example**
```
SplashScreen → SplashViewModel.navigationEvent.emit(NavigateToMenu)
  ↓
SplashRoute.LaunchedEffect collects event
  ↓
Calls onNavigateToMenu() callback
  ↓
AppNavHost receives callback
  ↓
navController.navigate(MenuRouteData) { popUpTo<SplashRouteData> { inclusive = true } }
  ↓
Menu feature composable renders
```

---

## 6. Dependencies Between Modules

### Dependency Graph

```
LauncherActivity
    ├── App (Application class)
    │   ├── Timber (logging)
    │   ├── Koin (DI)
    │   └── FeatureRegistry (dynamic discovery)
    │
    ├── AppTheme (compose theme)
    │
    └── AppContent
        └── AppNavHost
            ├── FeatureNavigationRegistry (discovery)
            ├── FeatureNavigationCallbacks (interface)
            ├── SplashRoute
            │   └── SplashViewModel (via Koin)
            │       └── AudioManager (injected)
            │
            └── Feature Routes (discovered dynamically)
                ├── GameRoute → GameViewModel
                ├── MenuRoute → MenuViewModel
                ├── LeaderboardRoute → LeaderboardViewModel
                └── SettingsRoute → SettingsViewModel
```

### Cross-Cutting Dependencies

**Notifications:**
- `LauncherActivity` → `NotificationScheduler` (lifecycle management)
- `NotificationScheduler` → WorkManager API
- `DailyQuizWorker` → Notification system

**Coroutines:**
- All ViewModels → `QzDispatchers` (via dependency injection)
- All business logic → `CoroutineScope` (Main dispatcher default)

**Data Access:**
- Features → `LocalDataManager` (for user preferences)
- Features → Domain/Data layer (repos, services)

---

## 7. Feature Registry Pattern (Discovery Mechanism)

### Manual Class Loading Strategy

**Rationale**: Avoids compile-time feature coupling while supporting dynamic loading

#### **DI Discovery** (`FeatureRegistry.kt`)
```kotlin
private val KNOWN_FEATURE_INITIALIZERS = listOf(
    "com.creative.aiquiz.feature.game.di.GameFeatureInitializer",
    "com.creative.aiquiz.feature.menu.di.MenuFeatureInitializer",
    // ...
)

KNOWN_FEATURE_INITIALIZERS.forEach { className ->
    try {
        val clazz = Class.forName(className)
        val initializer = clazz.getDeclaredConstructor().newInstance() as FeatureModuleInitializer
        modules.addAll(initializer.koinModules)
    } catch (e: ClassNotFoundException) {
        Timber.e("Feature module not found (may not be installed): $className")
    }
}
```

#### **Navigation Discovery** (`FeatureNavigationRegistry.kt`)
- Parallel pattern for navigation provider loading
- Same try/catch error handling

#### **Advantages**
- ✓ Dynamic feature loading without compilation
- ✓ Graceful missing module handling
- ✓ Readable error logging
- ✓ No reflection magic at compile time

#### **Limitations**
- ✗ Hardcoded class names (maintenance burden)
- ✗ No auto-discovery (ServiceLoader alternative exists)
- ✗ Requires manual sync with feature module names

---

## 8. Dispatcher Abstraction

### Purpose: Testability & Dependency Injection

#### **QzDispatchers Interface** (Core Module)
```kotlin
interface QzDispatchers {
    val io: CoroutineDispatcher
    val main: CoroutineDispatcher
}
```

#### **Implementation**
```kotlin
class QzDispatchersImpl : QzDispatchers {
    override val io: CoroutineDispatcher = Dispatchers.IO
    override val main: CoroutineDispatcher = Dispatchers.Main
}
```

#### **Provisioning** (CoreModule)
```kotlin
single<QzDispatchers> { QzDispatchersImpl() }
```

#### **Usage in Features**
```kotlin
// In ViewModel or UseCase
class SomeViewModel(
    private val dispatchers: QzDispatchers
) : ViewModel() {
    fun doWork() = viewModelScope.launch(dispatchers.io) {
        // Background work
    }
}
```

#### **Testing**
```kotlin
// In unit tests
val mockDispatchers = object : QzDispatchers {
    override val io = Dispatchers.Unconfined
    override val main = Dispatchers.Unconfined
}
val viewModel = SomeViewModel(dispatchers = mockDispatchers)
```

---

## 9. Entry Points & Initialization Flow

### Application Startup

```
1. System calls LauncherActivity.onCreate()
   └─ installSplashScreen()
   └─ setContent { AppTheme { AppContent() } }

2. AppContent() composable
   └─ rememberNavController()
   └─ AppNavHost(navController)

3. AppNavHost discovers features
   └─ FeatureNavigationRegistry.discoverFeatureNavigationProviders()
   └─ Dynamically registers all feature routes

4. SplashRoute renders
   └─ SplashViewModel loads via koinViewModel()
   └─ Displays loading screen

5. App.onCreate() (Application singleton)
   └─ Timber.plant(DebugTree)
   └─ startKoin {
       ├─ Load coreModule
       ├─ Load dataModule
       ├─ Load domainModule
       ├─ Load viewModelModule
       ├─ Load notificationModule
       └─ Discover & load feature modules
     }
   └─ NotificationChannelManager.createChannels()
```

### Critical Timing Note
- Koin initialization happens AFTER Compose setup starts
- Lazy loading of dependencies ensures no blocking on startup
- Feature discovery happens during AppNavHost composition (first render)

---

## 10. Key Architectural Patterns

### 1. Route Pattern
- Route file acts as integration layer between navigation and features
- ViewModel created inside route (via `koinViewModel<T>()`)
- Lifecycle-aware state collection
- Clean separation of concerns

### 2. Dynamic Feature Discovery
- Reflection-based manual loading of feature modules
- Graceful degradation if feature not installed
- Logging for debugging

### 3. Dependency Injection
- Koin for all dependency management
- Module-based organization
- Lazy single/factory scoping

### 4. Separation of Concerns
- **App module**: Entry point, routing, notifications
- **Core module**: Cross-cutting infrastructure (DI, dispatchers, utilities)
- **Feature modules**: Self-contained business features
- **Domain/Data layers**: Managers, repositories, services (separate modules)

### 5. Navigation Callbacks
- Standard interface for inter-feature communication
- Prevents circular dependencies
- Decoupled feature navigation

---

## 11. Notification System Integration

### Architecture

```
LauncherActivity
    ├─ onResume()  → notificationScheduler.cancel()
    └─ onPause()   → scheduleNotificationIfEnabled()
                       ├─ Read user settings (DataStore)
                       ├─ Check permission
                       └─ Schedule DailyQuizWorker

DailyNotificationScheduler (injected)
    ├─ scheduleDaily()
    │   └─ WorkManager.enqueueUniquePeriodicWork(
    │        DailyQuizWorker, delay=calcToTargetTime()
    │      )
    │
    └─ cancel()
        └─ WorkManager.cancelUniqueWork()

DailyQuizWorker (WorkManager task)
    └─ doWork() → Show notification (async background)

NotificationChannelManager (setup)
    └─ Called in App.onCreate()
    └─ Creates Android 8+ channels
```

### Lifecycle
- **User opens app**: Existing work cancelled (stop double notifications)
- **User leaves app**: New work scheduled for 20:00 (8 PM)
- **Target time hit**: WorkManager fires DailyQuizWorker in background
- **Permission/setting disabled**: Graceful skip with logging

---

## 12. Summary: Key Files by Responsibility

| Responsibility | Files |
|---|---|
| **Startup** | `LauncherActivity.kt`, `App.kt` |
| **Routing** | `AppNavHost.kt`, `AppContent.kt`, `SplashRoute.kt` |
| **DI Infrastructure** | `CoreModule.kt`, `FeatureRegistry.kt`, `AppModule.kt` |
| **Navigation Discovery** | `FeatureNavigationRegistry.kt`, `Routes.kt` |
| **Notifications** | `DailyNotificationScheduler.kt`, `DailyQuizWorker.kt`, `NotificationChannelManager.kt` |
| **Abstractions** | `QzDispatchers.kt`, `UseCase.kt`, `FlowUseCase.kt` |
| **UI (Splash)** | `SplashRoute.kt`, `SplashViewModel.kt`, `SplashScreen.kt` |
| **Utilities** | `DeviceIdProvider.kt`, `NumberFormatting.kt`, `BadgeType.kt` |

---

## Unresolved Questions

None at this time. Architecture is clearly documented with consistent patterns.
