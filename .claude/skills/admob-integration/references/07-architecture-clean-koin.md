# 07 — Architecture: Clean + MVVM + Koin + :ads Module

**Goal:** AdMob SDK types (`AdView`, `InterstitialAd`, `RewardedAd`, `AppOpenAd`, `NativeAd`, `LoadAdError`) MUST NOT leak above the `:ads` module. Domain and feature layers see only `AdRepository` interface returning `Result<Unit>`, `Boolean`, or domain-defined data classes.

## 1. Module Structure

```
:domain
└── repository/AdRepository.kt          # interface — no AdMob types

:ads (new module — com.android.library)
├── di/AdsModule.kt                     # Koin module
├── impl/AdRepositoryImpl.kt            # implements AdRepository
├── manager/
│   ├── BannerAdManager.kt              # internal
│   ├── InterstitialAdManager.kt        # internal
│   ├── RewardedAdManager.kt            # internal
│   ├── AppOpenAdManager.kt             # internal
│   └── NativeAdLoader.kt               # internal
├── compose/
│   ├── AdaptiveBannerAd.kt             # public composable
│   └── NativeAdCard.kt                 # public composable
└── model/
    ├── AdUnitIds.kt                    # data class — no AdMob types
    └── AdLoadError.kt                  # domain-mapped error sealed class

:app
└── App.kt                              # init MobileAds + AppOpenAdManager
```

## 2. Domain Interface

`:domain/.../repository/AdRepository.kt`:

```kotlin
interface AdRepository {
    // Banner — composable handles its own load/lifecycle, no method here

    // Interstitial
    fun preloadInterstitial()
    fun isInterstitialReady(): Boolean
    fun showInterstitialIfReady(activity: Activity): Boolean

    // Rewarded
    fun preloadRewarded()
    fun isRewardedReady(): Boolean
    fun showRewardedIfReady(
        activity: Activity,
        onReward: (amount: Int, type: String) -> Unit,
    ): Boolean

    // App Open — managed via AppOpenAdManager singleton, no method here unless
    // you need to disable for premium users
    fun setAdsEnabled(enabled: Boolean)
}
```

**Why no banner method:** Banners are UI-bound and best wired via Compose composable directly with `BuildConfig.ADMOB_BANNER`. Avoid adding `loadBanner(): AdView` since that leaks SDK types.

## 3. AdRepositoryImpl

`:ads/impl/AdRepositoryImpl.kt`:

```kotlin
internal class AdRepositoryImpl(
    private val appContext: Context,
    private val adUnits: AdUnitIds,
) : AdRepository {

    private val interstitial = InterstitialAdManager(appContext, adUnits.interstitial)
    private val rewarded = RewardedAdManager(appContext, adUnits.rewarded)
    private var adsEnabled: Boolean = true

    override fun preloadInterstitial() {
        if (adsEnabled) interstitial.load()
    }

    override fun isInterstitialReady(): Boolean = adsEnabled && interstitial.isReady()

    override fun showInterstitialIfReady(activity: Activity): Boolean {
        if (!adsEnabled) return false
        return interstitial.showIfReady(activity)
    }

    override fun preloadRewarded() {
        if (adsEnabled) rewarded.load()
    }

    override fun isRewardedReady(): Boolean = adsEnabled && rewarded.isReady()

    override fun showRewardedIfReady(
        activity: Activity,
        onReward: (Int, String) -> Unit,
    ): Boolean {
        if (!adsEnabled) return false
        return rewarded.showIfReady(activity, onReward)
    }

    override fun setAdsEnabled(enabled: Boolean) {
        adsEnabled = enabled
    }
}
```

## 4. AdUnitIds (Data Class)

`:ads/model/AdUnitIds.kt`:

```kotlin
data class AdUnitIds(
    val banner: String,
    val interstitial: String,
    val rewarded: String,
    val nativeAd: String,
    val appOpen: String,
)
```

## 5. Koin Module

`:ads/di/AdsModule.kt`:

```kotlin
val adsModule = module {
    single<AdUnitIds> {
        AdUnitIds(
            banner = BuildConfig.ADMOB_BANNER,
            interstitial = BuildConfig.ADMOB_INTERSTITIAL,
            rewarded = BuildConfig.ADMOB_REWARDED,
            nativeAd = BuildConfig.ADMOB_NATIVE,
            appOpen = BuildConfig.ADMOB_APP_OPEN,
        )
    }
    single<AdRepository> {
        AdRepositoryImpl(
            appContext = androidContext(),
            adUnits = get(),
        )
    }
    single {
        AppOpenAdManager(
            app = androidApplication(),
            adUnitId = get<AdUnitIds>().appOpen,
        )
    }
}
```

## 6. Wire into App

`:app/.../App.kt`:

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(adsModule, /* other modules */)
        }
        MobileAds.initialize(this) { /* ... */ }
        // Trigger AppOpenAdManager init via Koin (its `init { }` registers callbacks)
        get<AppOpenAdManager>().load()
    }
}
```

## 7. ViewModel Usage

```kotlin
class GameViewModel(
    private val adRepo: AdRepository,
) : ViewModel() {
    fun startLevel() {
        viewModelScope.launch { adRepo.preloadInterstitial() }
    }
    fun onLevelComplete(activity: Activity) {
        adRepo.showInterstitialIfReady(activity)
    }
}
```

## 8. Premium / Ad-Free Tier

When user upgrades, disable ads centrally:

```kotlin
class PaywallViewModel(
    private val adRepo: AdRepository,
    private val billing: BillingService,
) : ViewModel() {
    init {
        viewModelScope.launch {
            billing.isPremium.collect { isPremium ->
                adRepo.setAdsEnabled(!isPremium)
            }
        }
    }
}
```

## 9. :ads Module Gradle

Match the project's existing style (version catalog, build-logic conventions, plugin DSL). See `references/01-setup-and-gradle.md` Step 0 for discovery commands. Mirror `compileSdk`, `minSdk`, Kotlin/AGP versions from sibling modules — do NOT introduce new versions.

`:ads/build.gradle.kts` (catalog style):

```kotlin
plugins {
    alias(libs.plugins.android.library)         // or whatever the project uses
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.your.app.ads"
    compileSdk = libs.versions.compileSdk.get().toInt()  // or hardcoded to match siblings
    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        buildConfigField("String", "ADMOB_BANNER", "\"...\"")
        // ... other ad units
    }
    buildFeatures { buildConfig = true; compose = true }
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.play.services.ads)
    implementation(libs.koin.android)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
}
```

If the project uses convention plugins in `build-logic/` (e.g. `id("convention.android.library")`), prefer applying those instead of declaring everything inline.

## Anti-Patterns (NEVER DO)

```kotlin
// ❌ Leaking AdMob types
interface BadAdRepository {
    fun getInterstitial(): InterstitialAd  // leaks SDK type
    fun loadBannerAdView(): AdView          // leaks SDK type
}

// ❌ Hardcoded ad unit IDs
class BadManager {
    private val unitId = "ca-app-pub-1234567890123456/9876543210"
}

// ❌ Activity reference held by manager
class LeakyManager(val activity: Activity) // leaks Activity
```
