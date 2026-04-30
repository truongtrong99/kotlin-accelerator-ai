# 10 — Testing, Debugging, Performance

## 1. Test Ad Unit IDs (Google's Official)

NEVER use real ad units in development. NEVER click real ads on real units (account suspension risk).

| Format | Test Unit ID |
|--------|--------------|
| Banner (legacy) | `ca-app-pub-3940256099942544/6300978111` |
| Banner (adaptive) | `ca-app-pub-3940256099942544/9214589741` |
| Interstitial | `ca-app-pub-3940256099942544/1033173712` |
| Rewarded | `ca-app-pub-3940256099942544/5224354917` |
| Rewarded Interstitial | `ca-app-pub-3940256099942544/5354046379` |
| Native Advanced | `ca-app-pub-3940256099942544/2247696110` |
| Native Video | `ca-app-pub-3940256099942544/1044960115` |
| App Open | `ca-app-pub-3940256099942544/9257395921` |
| Test App ID (Manifest) | `ca-app-pub-3940256099942544~3347511713` |

```kotlin
object TestAdUnits {
    const val BANNER = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
    const val NATIVE = "ca-app-pub-3940256099942544/2247696110"
    const val APP_OPEN = "ca-app-pub-3940256099942544/9257395921"
}
```

## 2. Test Device Setup (For Real Ad Units)

If you must test with REAL ad unit IDs, register your device as a test device:

```kotlin
val configuration = RequestConfiguration.Builder()
    .setTestDeviceIds(listOf("33BE2250B43518CCDA7DE426D04EE232"))
    .build()
MobileAds.setRequestConfiguration(configuration)
```

**Find device hashed ID:**

```bash
adb logcat | grep -i "RequestConfiguration.Builder().setTestDeviceIds"
```

Or programmatically:

```kotlin
val deviceId = MediaDrm(UUID.randomUUID()).run { /* get unique hash */ }
```

After first ad request, logcat prints:

```text
Use RequestConfiguration.Builder().setTestDeviceIds(Arrays.asList("ABC123...")) to get test ads on this device.
```

## 3. Ad Inspector (Live Debugging)

Launch the in-app debugging UI to inspect requests, latency, fill rate, mediation:

```kotlin
if (BuildConfig.DEBUG) {
    Button(onClick = {
        MobileAds.openAdInspector(context) { error ->
            error?.let { Timber.e("Ad Inspector: ${it.message}") }
        }
    }) { Text("Open Ad Inspector") }
}
```

## 4. Common Errors

| Code | Constant | Reason | Fix |
|------|----------|--------|-----|
| 0 | `ERROR_CODE_INTERNAL_ERROR` | SDK bug or backend error | Retry with backoff; update SDK |
| 1 | `ERROR_CODE_INVALID_REQUEST` | Malformed request, wrong unit ID | Verify ad unit ID, request params |
| 2 | `ERROR_CODE_NETWORK_ERROR` | No internet | Check connectivity, retry |
| 3 | `ERROR_CODE_NO_FILL` | No ad available | Increase capping window, check mediation |
| 8 | `ERROR_CODE_APP_ID_MISSING` | Manifest missing APP_ID | Add `APPLICATION_ID` meta-data |
| 9 | `ERROR_CODE_MEDIATION_NO_FILL` | No ad from any mediator | Add direct AdMob demand |
| 10 | `ERROR_CODE_REQUEST_ID_MISMATCH` | Request ID corruption | Reset request, retry |

```kotlin
override fun onAdFailedToLoad(error: LoadAdError) {
    Timber.e("Ad failed: code=${error.code} domain=${error.domain} msg=${error.message}")
    error.responseInfo?.let { Timber.d("Mediation: ${it.mediationAdapterClassName}") }
}
```

## 5. Performance — ANR Prevention

```kotlin
// ❌ Loading on main thread blocks UI
override fun onCreate() {
    InterstitialAd.load(this, ...) // OK, AdMob async
    Thread.sleep(2000)              // BAD if you do this in callback
}

// ✅ Load async, show on main
viewModelScope.launch {
    adRepo.preloadInterstitial() // returns immediately, async
}
```

## 6. Memory Leaks

```kotlin
// ❌ Activity context held forever
class GlobalAds private constructor(val activity: Activity) // LEAK

// ✅ Application context for loading
class AdsManager(private val appContext: Context) {
    fun show(activity: Activity) { /* pass at show time */ }
}

// ✅ Compose disposal
DisposableEffect(Unit) { onDispose { adView?.destroy() } }

// ✅ ViewModel cleanup
override fun onCleared() {
    nativeAds.forEach { it.destroy() }
    super.onCleared()
}
```

## 7. Frequency Capping Strategy

| Format | Recommendation |
|--------|----------------|
| Banner | Always visible, OK |
| Interstitial | 1 per session, then 1 per 3 minutes after natural break |
| Rewarded | Unlimited (user-initiated) |
| App Open | 1 per 4 hours minimum interval |
| Native | 1 per 3 feed items minimum |

Use Firebase Remote Config for runtime tuning:

```kotlin
val maxInterstitialsPerSession = remoteConfig.getLong("ads_interstitial_max_per_session")
```

## 8. Verification Workflow

```bash
# Compile :ads module without google-services.json
./gradlew :ads:compileDebugKotlin

# Full debug build
./gradlew :app:assembleDebug

# Install and watch logs
./gradlew :app:installDebug
adb logcat -s Ads AdMob

# Verify release ad units (no test units)
./gradlew :app:assembleRelease
unzip -p app/build/outputs/apk/release/app-release.apk classes.dex | strings | grep "ca-app-pub"
```

## 9. Unit Test Pattern (AdRepository)

```kotlin
class AdRepositoryImplTest {
    private val mockInterstitial: InterstitialAdManager = mockk(relaxed = true)
    // ... wire via reflection or refactor for injection

    @Test
    fun `showInterstitialIfReady returns false when ads disabled`() {
        val repo = AdRepositoryImpl(mockk(), AdUnitIds("","","","",""))
        repo.setAdsEnabled(false)
        assertFalse(repo.showInterstitialIfReady(mockk()))
    }
}
```

For full coverage, mock the manager interfaces (extract them) rather than mocking AdMob SDK classes directly — MockK struggles with `final` AdMob types.

## 10. Pre-Release Checklist

- [ ] Real ad unit IDs only in `release` buildType
- [ ] Test device IDs purged from release config
- [ ] ProGuard rules verified (enable `minifyEnabled true` in release)
- [ ] AdMob policy review: ad placement, "Ad" labels, no overlap with content
- [ ] Privacy options menu visible to EU users
- [ ] App Open frequency capped (≥4h interval)
- [ ] No interstitials on app launch or mid-task
- [ ] Verified `MobileAds.initialize()` called only after consent
- [ ] No real ad clicks during QA (use test ads)
