# 03 — Native Ads (Advanced)

**Best for:** Feed integration, content-native placement, higher engagement.

Native ads return raw asset data (`headline`, `body`, `callToAction`, `images`, `mediaContent`, `icon`, `advertiser`, `starRating`, `price`, `store`). The host app renders them — must register every visible asset on a `NativeAdView`.

## 1. Compose — Render in LazyColumn

```kotlin
@Composable
fun NativeAdCard(
    nativeAd: NativeAd,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        factory = { ctx ->
            // Inflate XML so we can register asset views with NativeAdView
            LayoutInflater.from(ctx)
                .inflate(R.layout.layout_native_ad, null) as NativeAdView
        },
        update = { view ->
            populate(view, nativeAd)
        },
    )
}

private fun populate(view: NativeAdView, ad: NativeAd) {
    val headline = view.findViewById<TextView>(R.id.ad_headline)
    val body = view.findViewById<TextView>(R.id.ad_body)
    val cta = view.findViewById<MaterialButton>(R.id.ad_call_to_action)
    val media = view.findViewById<MediaView>(R.id.ad_media)
    val icon = view.findViewById<ImageView>(R.id.ad_icon)

    headline.text = ad.headline
    body.text = ad.body
    cta.text = ad.callToAction
    ad.icon?.drawable?.let { icon.setImageDrawable(it) }

    view.headlineView = headline
    view.bodyView = body
    view.callToActionView = cta
    view.mediaView = media
    view.iconView = icon

    view.setNativeAd(ad)
}
```

## 2. XML Native Ad Layout

`res/layout/layout_native_ad.xml`:

```xml
<com.google.android.gms.ads.nativead.NativeAdView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">

    <com.google.android.material.card.MaterialCardView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        app:cardCornerRadius="12dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="12dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center_vertical">

                <ImageView
                    android:id="@+id/ad_icon"
                    android:layout_width="40dp"
                    android:layout_height="40dp" />

                <TextView
                    android:id="@+id/ad_headline"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="8dp"
                    android:textAppearance="?attr/textAppearanceTitleMedium" />

                <!-- Sponsored label REQUIRED by AdMob policy -->
                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="Ad"
                    android:padding="4dp"
                    android:background="@drawable/bg_ad_label"
                    android:textColor="?attr/colorOnPrimary" />
            </LinearLayout>

            <com.google.android.gms.ads.nativead.MediaView
                android:id="@+id/ad_media"
                android:layout_width="match_parent"
                android:layout_height="200dp"
                android:layout_marginTop="8dp" />

            <TextView
                android:id="@+id/ad_body"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:maxLines="2"
                android:textAppearance="?attr/textAppearanceBodyMedium" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/ad_call_to_action"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                style="@style/Widget.Material3.Button" />
        </LinearLayout>
    </com.google.android.material.card.MaterialCardView>
</com.google.android.gms.ads.nativead.NativeAdView>
```

## 3. NativeAdLoader — Load N Ads

```kotlin
class NativeAdRepository(private val context: Context) {
    private val cache = mutableListOf<NativeAd>()

    fun preload(adUnitId: String, count: Int = 5, onLoaded: (List<NativeAd>) -> Unit) {
        val loaded = mutableListOf<NativeAd>()
        val loader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { ad ->
                loaded += ad
                if (loaded.size == count) {
                    cache += loaded
                    onLoaded(loaded.toList())
                }
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Timber.e("Native load failed: ${error.message}")
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_LANDSCAPE)
                    .setRequestMultipleImages(false)
                    .build()
            )
            .build()

        loader.loadAds(AdRequest.Builder().build(), count)
    }

    fun release() {
        cache.forEach { it.destroy() }
        cache.clear()
    }
}
```

## 4. LazyColumn Integration

```kotlin
@Composable
fun FeedScreen(items: List<FeedItem>, ads: List<NativeAd>) {
    LazyColumn {
        itemsIndexed(items) { index, item ->
            FeedItemRow(item)
            // Insert native ad every 5 items
            if (index % 5 == 4) {
                ads.getOrNull(index / 5)?.let { ad ->
                    NativeAdCard(ad)
                }
            }
        }
    }
}
```

## Pitfalls

1. **Forgotten `setNativeAd(ad)`:** Without this, click tracking and impressions don't fire.
2. **Asset views not registered:** Each visible TextView/ImageView/Button MUST be assigned to `view.headlineView`, `view.bodyView`, etc. — or AdMob policy violation.
3. **Missing "Ad" label:** AdMob policy requires a clear "Ad" / "Sponsored" indicator. Suspension risk if missing.
4. **Memory leak:** Call `nativeAd.destroy()` when unloading screen / clearing list.
5. **Compose AsyncImage for `images.firstOrNull()?.uri`:** OK for icon/static images; for video/animated content use `MediaView` (not Compose `Image`).
6. **Recomposition:** Pass stable `NativeAd` reference; AdMob's `NativeAd` instances are not stable for Compose — wrap in a stable holder or use `key()`.
