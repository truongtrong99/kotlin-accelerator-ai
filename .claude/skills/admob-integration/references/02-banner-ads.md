# 02 — Banner Ads (Adaptive, Anchored, Collapsible)

**Best for:** Top/bottom of screen, lightweight monetization. Loads once and stays visible.

## Banner Sizes

| Size | API | Use case |
|------|-----|----------|
| `AdSize.BANNER` (320x50) | Static | Legacy, fixed size |
| `AdSize.LARGE_BANNER` (320x100) | Static | Larger fixed |
| `AdSize.MEDIUM_RECTANGLE` (300x250) | Static | Inline content |
| Anchored adaptive | `getCurrentOrientationAnchoredAdaptiveBannerAdSize()` | Recommended for top/bottom |
| Inline adaptive | `getInlineAdaptiveBannerAdSize()` | Recommended in scroll views |
| Collapsible | `AdRequest` extras `collapsible=top` or `collapsible=bottom` | User-dismissible |

## 1. Compose — Anchored Adaptive Banner

Use `AndroidView` with `factory` (loads once) and `DisposableEffect` (destroys on unmount).

```kotlin
@Composable
fun AdaptiveBannerAd(
    adUnitId: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val widthDp = configuration.screenWidthDp

    val adSize = remember(widthDp) {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
    }

    var adView: AdView? by remember { mutableStateOf(null) }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = with(LocalDensity.current) { adSize.height.toDp() }),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(adSize)
                this.adUnitId = adUnitId
                loadAd(AdRequest.Builder().build())
                adView = this
            }
        },
        update = { /* no-op — never call loadAd here */ },
    )

    DisposableEffect(Unit) {
        onDispose { adView?.destroy() }
    }
}
```

**Usage:**

```kotlin
@Composable
fun HomeScreen() {
    Column {
        // ... content
        AdaptiveBannerAd(
            adUnitId = BuildConfig.ADMOB_BANNER,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}
```

## 2. Compose — Collapsible Banner

```kotlin
val adRequest = AdRequest.Builder()
    .addNetworkExtrasBundle(
        AdMobAdapter::class.java,
        bundleOf("collapsible" to "bottom"), // or "top"
    )
    .build()
adView.loadAd(adRequest)
```

## 3. XML Layout

`res/layout/fragment_home.xml`:

```xml
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <!-- Content -->

    <com.google.android.gms.ads.AdView
        android:id="@+id/adView"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|center_horizontal"
        app:adSize="BANNER"
        app:adUnitId="@string/banner_ad_unit_id" />
</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

## 4. XML — Fragment / Activity Loading

```kotlin
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.adView.adListener = object : AdListener() {
            override fun onAdLoaded() = Timber.d("Banner loaded")
            override fun onAdFailedToLoad(error: LoadAdError) =
                Timber.e("Banner failed: ${error.code} ${error.message}")
        }

        binding.adView.loadAd(AdRequest.Builder().build())
    }

    override fun onPause() {
        binding.adView.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        binding.adView.resume()
    }

    override fun onDestroyView() {
        binding.adView.destroy()
        _binding = null
        super.onDestroyView()
    }
}
```

## 5. XML — Adaptive in Code

```kotlin
val display = requireActivity().windowManager.defaultDisplay
val outMetrics = DisplayMetrics().also { display.getMetrics(it) }
val density = outMetrics.density
val adWidthPixels = binding.adContainer.width.takeIf { it > 0 } ?: outMetrics.widthPixels
val adWidth = (adWidthPixels / density).toInt()

val adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(requireContext(), adWidth)
val adView = AdView(requireContext()).apply {
    setAdSize(adSize)
    adUnitId = getString(R.string.banner_ad_unit_id)
}
binding.adContainer.removeAllViews()
binding.adContainer.addView(adView)
adView.loadAd(AdRequest.Builder().build())
```

## Pitfalls

1. **Reload thrashing:** Calling `loadAd()` inside `AndroidView.update` reloads on every recomposition. Only load in `factory`.
2. **Forgotten destroy:** Without `onDestroyView()`/`DisposableEffect`, banner leaks Activity context.
3. **Wrong width for adaptive:** Use the available container width in dp, not `screenWidthDp`, for inline adaptive in scrolling content.
4. **`adSize` order:** `setAdSize()` MUST be called before `loadAd()` and before the view is attached.
