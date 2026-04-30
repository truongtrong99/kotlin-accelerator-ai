# 05 — Rewarded Video Ads

**Best for:** Optional opt-in rewards (extra lives, in-game currency, content unlock).

User MUST initiate ("Watch ad to earn 100 coins"). NEVER auto-play.

## 1. RewardedAdManager

```kotlin
class RewardedAdManager(
    private val appContext: Context,
    private val adUnitId: String,
) {
    private var ad: RewardedAd? = null
    private var isLoading: Boolean = false
    private var attempts: Int = 0
    private var lastFailedAt: Long = 0L

    private val backoffMs: Long get() = min(60_000L, 1000L shl min(attempts, 6))

    fun load() {
        if (ad != null || isLoading) return
        if (System.currentTimeMillis() - lastFailedAt < backoffMs) return

        isLoading = true
        RewardedAd.load(
            appContext,
            adUnitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(loaded: RewardedAd) {
                    isLoading = false
                    attempts = 0
                    ad = loaded.also(::wireCallbacks)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    ad = null
                    attempts += 1
                    lastFailedAt = System.currentTimeMillis()
                    Timber.e("Rewarded load failed: ${error.code} ${error.message}")
                }
            },
        )
    }

    fun isReady(): Boolean = ad != null

    /**
     * @param onReward called when user earns reward. Pass amount + type.
     * @param onNotReady called when no ad cached. Caller can show "Try later" UI.
     * @return true if show was initiated, false if not ready.
     */
    fun showIfReady(
        activity: Activity,
        onReward: (amount: Int, type: String) -> Unit,
        onNotReady: () -> Unit = {},
    ): Boolean {
        val current = ad ?: run {
            load()
            onNotReady()
            return false
        }
        current.show(activity) { reward ->
            // CRITICAL: this fires only when user fully watches the video
            onReward(reward.amount, reward.type)
        }
        return true
    }

    private fun wireCallbacks(loaded: RewardedAd) {
        loaded.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad = null
                load()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Timber.e("Rewarded show failed: ${error.message}")
                ad = null
                load()
            }
        }
    }
}
```

## 2. Compose Usage

```kotlin
@Composable
fun ContinueWithAdDialog(
    onWatched: (coins: Int) -> Unit,
    onDismiss: () -> Unit,
    viewModel: ContinueViewModel = koinViewModel(),
) {
    val activity = LocalContext.current as Activity
    val isReady by viewModel.rewardedReady.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Need an extra life?") },
        text = { Text("Watch a quick ad to continue.") },
        confirmButton = {
            Button(
                enabled = isReady,
                onClick = {
                    viewModel.showRewardedAd(activity, onReward = onWatched)
                },
            ) {
                Text(if (isReady) "Watch ad" else "Loading…")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("No thanks") }
        },
    )
}
```

## 3. ViewModel

```kotlin
class ContinueViewModel(private val adRepo: AdRepository) : ViewModel() {
    private val _rewardedReady = MutableStateFlow(false)
    val rewardedReady = _rewardedReady.asStateFlow()

    init {
        viewModelScope.launch {
            adRepo.preloadRewarded()
            _rewardedReady.value = adRepo.isRewardedReady()
        }
    }

    fun showRewardedAd(activity: Activity, onReward: (Int) -> Unit) {
        adRepo.showRewardedIfReady(
            activity,
            onReward = { amount, _ -> onReward(amount) },
        )
    }
}
```

## 4. Server-Side Verification (SSV) — Recommended

For real currency / valuable rewards, enable SSV in AdMob console. SDK passes a callback URL with signed reward data; your backend verifies signature before granting reward. Out of scope for this skill — see [SSV docs](https://developers.google.com/admob/android/ssv).

## Rewarded Interstitial vs Rewarded

| | Rewarded | Rewarded Interstitial |
|---|---|---|
| User initiation | Required (button tap) | Optional (auto with skip option) |
| Use case | Earn currency, hint | Reward at level transition |
| API | `RewardedAd` | `RewardedInterstitialAd` |

## Pitfalls

1. **Reward fires before dismiss:** `onUserEarnedReward` fires when user finishes watching, NOT on dismiss. Hold the reward until callback.
2. **Reward fires twice:** Don't grant reward in both callback AND `onAdDismissed`. Use the listener parameter only.
3. **Show without user action:** AdMob policy violation. User must tap a button labeled "Watch ad".
4. **Disabled button confuses users:** Show "Loading…" or queue the action; preload aggressively.
