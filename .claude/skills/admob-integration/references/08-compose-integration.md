# 08 — Jetpack Compose Integration Patterns

AdMob SDK is View-based. Bridge to Compose via `AndroidView` + lifecycle-safe disposal.

## 1. Core Pattern: AndroidView + DisposableEffect

```kotlin
@Composable
fun AdaptiveBannerAd(adUnitId: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val width = LocalConfiguration.current.screenWidthDp
    val adSize = remember(width) {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, width)
    }

    var adView: AdView? by remember { mutableStateOf(null) }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(adSize)
                this.adUnitId = adUnitId
                loadAd(AdRequest.Builder().build())
                adView = this
            }
        },
        update = { /* never call loadAd here */ },
    )

    DisposableEffect(Unit) {
        onDispose { adView?.destroy() }
    }
}
```

## 2. Lifecycle-Aware Pause/Resume

For banners that benefit from pause/resume (saves battery):

```kotlin
@Composable
fun LifecycleAwareBannerAd(adUnitId: String, modifier: Modifier = Modifier) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var adView: AdView? by remember { mutableStateOf(null) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                this.adUnitId = adUnitId
                loadAd(AdRequest.Builder().build())
                adView = this
            }
        },
    )

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> adView?.pause()
                Lifecycle.Event.ON_RESUME -> adView?.resume()
                Lifecycle.Event.ON_DESTROY -> adView?.destroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView?.destroy()
        }
    }
}
```

## 3. Native Ad in LazyColumn

```kotlin
@Composable
fun FeedScreen(
    items: List<FeedItem>,
    nativeAds: List<NativeAd>,
) {
    LazyColumn {
        itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
            FeedItemRow(item)
            if (index > 0 && index % 5 == 0) {
                nativeAds.getOrNull(index / 5)?.let { ad ->
                    key(ad.responseInfo?.responseId) {
                        NativeAdCard(ad)
                    }
                }
            }
        }
    }
}
```

**Why `key(ad.responseInfo?.responseId)`:** `NativeAd` is not stable for Compose; using a key prevents recomposition from re-binding stale state.

## 4. Stable State Wrapper

Wrap ad state in `@Stable` class to prevent unnecessary recomposition:

```kotlin
@Stable
class AdSlotState(
    initialAd: NativeAd? = null,
) {
    var nativeAd: NativeAd? by mutableStateOf(initialAd)
        private set

    fun update(ad: NativeAd?) {
        nativeAd?.destroy() // free old
        nativeAd = ad
    }
}

@Composable
fun rememberAdSlotState(): AdSlotState {
    val state = remember { AdSlotState() }
    DisposableEffect(state) {
        onDispose { state.update(null) }
    }
    return state
}
```

## 5. ViewModel-Driven Ad State

```kotlin
class FeedViewModel(
    private val nativeAdRepo: NativeAdRepository,
) : ViewModel() {
    private val _ads = MutableStateFlow<List<NativeAd>>(emptyList())
    val ads = _ads.asStateFlow()

    init {
        nativeAdRepo.preload(count = 5) { loaded ->
            _ads.value = loaded
        }
    }

    override fun onCleared() {
        _ads.value.forEach { it.destroy() }
        super.onCleared()
    }
}

@Composable
fun FeedRoute(viewModel: FeedViewModel = koinViewModel()) {
    val ads by viewModel.ads.collectAsStateWithLifecycle()
    FeedScreen(items = sampleItems, nativeAds = ads)
}
```

## 6. LocalContext Rules

| Use case | Correct |
|----------|---------|
| Inside `AndroidView.factory` | `factory = { ctx -> AdView(ctx) }` — use the lambda's `ctx`, NOT `LocalContext.current` |
| Compute adSize | `LocalContext.current` outside factory, then `remember` |
| Pass Activity to `show()` | Cast at call site: `LocalContext.current as Activity` (or use `LocalActivity.current` from compose 1.7+) |

## 7. Recomposition Pitfalls

```kotlin
// ❌ Reloads on every recomposition
AndroidView(
    factory = { ctx -> AdView(ctx) },
    update = { it.loadAd(AdRequest.Builder().build()) }, // BAD
)

// ✅ Loads once
AndroidView(
    factory = { ctx ->
        AdView(ctx).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = "..."
            loadAd(AdRequest.Builder().build())
        }
    },
    update = { /* no-op */ },
)
```

## 8. Configuration Changes

For orientation changes, use `ConfigurationChanges` handling — but generally let Compose recompose and reload by varying the `key`:

```kotlin
val orientation = LocalConfiguration.current.orientation
key(orientation) {
    AdaptiveBannerAd(adUnitId = BuildConfig.ADMOB_BANNER)
}
```

## 9. Testing Compose Ad Composables

Use Compose UI tests with a fake `AdRepository`:

```kotlin
@Test
fun rewarded_button_disabled_when_not_ready() {
    val fake = FakeAdRepository(rewardedReady = false)
    composeTestRule.setContent {
        ContinueWithAdDialog(
            onWatched = {},
            onDismiss = {},
            viewModel = ContinueViewModel(fake),
        )
    }
    composeTestRule.onNodeWithText("Loading…").assertIsDisplayed()
}
```

Don't render real `AdView` in tests — mock the repository surface.

## Pitfalls

1. **`AdView` leaks Compose `Context`:** Always destroy on `onDispose`.
2. **Loading inside `update`:** Causes infinite reload thrash + ANR.
3. **Passing `LocalContext.current` to AdView constructor:** Use `factory`'s `ctx` parameter — that one is correctly scoped to the View's parent.
4. **Forgetting `key()` on native ad:** Stale rendering when list reshuffles.
5. **`MediaView` not registered:** Native ad video won't play if `view.mediaView = mediaView` is missing.
