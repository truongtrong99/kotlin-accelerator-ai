# 06 — App Open Ads

**Best for:** Cold start (after splash) and warm start (background → foreground). NEVER on first launch unless splash hides loading.

**Critical rule:** Use `Application.ActivityLifecycleCallbacks` + `ProcessLifecycleOwner`, NOT `Activity.onCreate`.

## 1. AppOpenAdManager (lifecycle-aware singleton)

```kotlin
class AppOpenAdManager(
    private val app: Application,
    private val adUnitId: String,
) : Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    private var ad: AppOpenAd? = null
    private var isLoading: Boolean = false
    private var loadTimeMillis: Long = 0L
    private var currentActivity: Activity? = null
    private var isShowing: Boolean = false

    init {
        app.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    fun load() {
        if (ad != null && !isAdExpired()) return
        if (isLoading) return

        isLoading = true
        AppOpenAd.load(
            app,
            adUnitId,
            AdRequest.Builder().build(),
            object : AppOpenAdLoadCallback() {
                override fun onAdLoaded(loaded: AppOpenAd) {
                    isLoading = false
                    ad = loaded.also(::wireCallbacks)
                    loadTimeMillis = System.currentTimeMillis()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    Timber.e("AppOpen load failed: ${error.message}")
                }
            },
        )
    }

    private fun wireCallbacks(loaded: AppOpenAd) {
        loaded.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad = null
                isShowing = false
                load()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                ad = null
                isShowing = false
                load()
            }

            override fun onAdShowedFullScreenContent() {
                isShowing = true
            }
        }
    }

    private fun isAdExpired(): Boolean =
        System.currentTimeMillis() - loadTimeMillis > FOUR_HOURS_MS

    fun showIfAvailable(onAdComplete: () -> Unit = {}) {
        val activity = currentActivity ?: return onAdComplete()
        if (isShowing) return
        val current = ad ?: run {
            load()
            return onAdComplete()
        }
        if (isAdExpired()) {
            ad = null
            load()
            return onAdComplete()
        }

        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad = null
                isShowing = false
                load()
                onAdComplete()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                ad = null
                isShowing = false
                load()
                onAdComplete()
            }

            override fun onAdShowedFullScreenContent() {
                isShowing = true
            }
        }
        current.show(activity)
    }

    // ProcessLifecycleOwner — fires on warm start (foreground)
    override fun onStart(owner: LifecycleOwner) {
        // Skip warm start show if previous Activity dismissed an ad
        if (!isShowing) showIfAvailable()
    }

    // ActivityLifecycleCallbacks
    override fun onActivityCreated(a: Activity, b: Bundle?) {}
    override fun onActivityStarted(a: Activity) {
        if (!isShowing) currentActivity = a
    }
    override fun onActivityResumed(a: Activity) { currentActivity = a }
    override fun onActivityPaused(a: Activity) {}
    override fun onActivityStopped(a: Activity) {}
    override fun onActivitySaveInstanceState(a: Activity, b: Bundle) {}
    override fun onActivityDestroyed(a: Activity) {
        if (currentActivity === a) currentActivity = null
    }

    companion object {
        private const val FOUR_HOURS_MS = 4 * 60 * 60 * 1000L
    }
}
```

## 2. Wire in Application

```kotlin
class App : Application() {
    private lateinit var appOpenAdManager: AppOpenAdManager

    override fun onCreate() {
        super.onCreate()
        // 1. Consent first (if EU/UK)
        // 2. MobileAds.initialize()
        // 3. Construct AppOpenAdManager and load
        appOpenAdManager = AppOpenAdManager(this, BuildConfig.ADMOB_APP_OPEN)
        appOpenAdManager.load()
    }
}
```

## 3. Cold Start Pattern (Splash hides load)

```kotlin
class LauncherActivity : ComponentActivity() {
    private val appOpenAdManager: AppOpenAdManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { true }
        super.onCreate(savedInstanceState)

        // Show app open after a short timeout, then proceed
        lifecycleScope.launch {
            delay(2000) // Let assets load
            appOpenAdManager.showIfAvailable {
                // Navigate to main screen
                navigateToMain()
            }
        }
    }
}
```

## 4. Frequency Capping

App Open should NOT show on every foreground. Apply rules:

```kotlin
class AppOpenAdManager(...) : ... {
    private var lastShownAt: Long = 0L
    private val MIN_INTERVAL_MS = 4 * 60 * 60 * 1000L // 4 hours

    fun showIfAvailable(...) {
        if (System.currentTimeMillis() - lastShownAt < MIN_INTERVAL_MS) return onAdComplete()
        // ... existing show logic
        lastShownAt = System.currentTimeMillis()
    }
}
```

## Pitfalls

1. **Showing on first install:** Bad UX. Defer first show until at least one app session.
2. **Showing while another fullscreen ad is up:** Track `isShowing` flag.
3. **Showing in `Activity.onCreate`:** The Activity may not be foregrounded yet → AdMob throws. Use `ProcessLifecycleOwner.onStart` or `ActivityLifecycleCallbacks.onActivityStarted`.
4. **No expiry check:** App Open Ads expire after 4 hours. Reload after expiry.
5. **Showing in transitions between your own Activities:** Causes flicker. Track activity lifecycle and only show on app-level resume.
6. **Background → foreground while another ad shows:** Skip with `isShowing` guard.
