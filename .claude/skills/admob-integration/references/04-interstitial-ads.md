# 04 — Interstitial Ads

**Best for:** Natural pause points (level transitions, between articles). NEVER on app launch or mid-task.

**Pattern:** Load → wait → show → reload after dismiss.

## 1. InterstitialAdManager

```kotlin
class InterstitialAdManager(
    private val appContext: Context,
    private val adUnitId: String,
) {
    private var ad: InterstitialAd? = null
    private var isLoading: Boolean = false
    private var lastFailedAt: Long = 0L

    private val backoffMs: Long get() {
        // Exponential backoff: 1s, 2s, 4s, 8s, capped at 60s
        return min(60_000L, 1000L shl min(attempts, 6))
    }
    private var attempts: Int = 0

    fun load() {
        if (ad != null || isLoading) return
        if (System.currentTimeMillis() - lastFailedAt < backoffMs) return

        isLoading = true
        InterstitialAd.load(
            appContext,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loaded: InterstitialAd) {
                    isLoading = false
                    attempts = 0
                    ad = loaded.also(::wireCallbacks)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    ad = null
                    attempts += 1
                    lastFailedAt = System.currentTimeMillis()
                    Timber.e("Interstitial load failed: ${error.code} ${error.message}")
                }
            },
        )
    }

    fun isReady(): Boolean = ad != null

    /**
     * @return true if ad was shown, false if not ready (caller should fallback).
     */
    fun showIfReady(activity: Activity): Boolean {
        val current = ad ?: run {
            load() // kick off preload for next attempt
            return false
        }
        current.show(activity)
        return true
    }

    private fun wireCallbacks(loaded: InterstitialAd) {
        loaded.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                Timber.d("Interstitial shown")
            }

            override fun onAdDismissedFullScreenContent() {
                Timber.d("Interstitial dismissed")
                ad = null
                load() // preload next
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Timber.e("Interstitial show failed: ${error.message}")
                ad = null
                load()
            }

            override fun onAdImpression() {
                Timber.d("Interstitial impression")
            }
        }
    }
}
```

## 2. ViewModel Integration

```kotlin
class GameViewModel(
    private val adRepo: AdRepository,
) : ViewModel() {

    fun onLevelStarted() {
        // Preload while user is busy playing
        viewModelScope.launch { adRepo.preloadInterstitial() }
    }

    fun onLevelComplete(activity: Activity, onContinue: () -> Unit) {
        // Show on natural break, fallback if not ready
        if (!adRepo.showInterstitialIfReady(activity)) {
            onContinue()
        } else {
            // Continue after dismiss — wire via callback or LiveEvent
            onContinue()
        }
    }
}
```

## 3. Compose Integration

```kotlin
@Composable
fun GameScreen(viewModel: GameViewModel = koinViewModel()) {
    val activity = LocalContext.current as Activity
    LaunchedEffect(Unit) { viewModel.onLevelStarted() }

    GameContent(
        onLevelComplete = {
            viewModel.onLevelComplete(activity) {
                // Navigate to next level
            }
        },
    )
}
```

## 4. AdRepository Surface

Hide `InterstitialAd` SDK type behind `AdRepository`:

```kotlin
interface AdRepository {
    fun preloadInterstitial()
    fun isInterstitialReady(): Boolean
    fun showInterstitialIfReady(activity: Activity): Boolean
}
```

## Pitfalls

1. **No preload:** Loading on the show point causes 1–3s delay → users see blank screen → bad UX.
2. **Show on app cold start:** Violates AdMob policy; use App Open ad instead.
3. **Show during gameplay:** AdMob policy violation.
4. **Reload on `onAdFailedToLoad`:** Causes infinite reload loop on persistent error. Use exponential backoff.
5. **Hold reference after `onAdDismissed`:** Each `InterstitialAd` is single-use — null out and reload.
6. **Show without checking `isReady()`:** `show()` on null is a no-op; user clicks "next" expecting transition, sees nothing.
