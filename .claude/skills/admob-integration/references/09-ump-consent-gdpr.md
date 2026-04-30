# 09 — UMP / GDPR / CCPA Consent

**Required:** EU/UK distribution AND US states (Colorado, Connecticut, Virginia, Utah as of 2025).

UMP = User Messaging Platform. SDK presents Google-certified consent form, stores user choice.

## 1. Add Dependency

```kotlin
// Pick latest stable from https://developers.google.com/admob/android/privacy
// If project uses libs.versions.toml, prefer catalog reference (libs.user.messaging.platform).
implementation("com.google.android.ump:user-messaging-platform:PICK_LATEST_STABLE")
```

## 2. AdMob Console Setup

1. AdMob Console → Privacy & messaging → GDPR / IAB TCF / US states.
2. Configure your published consent message (what vendors, what data).
3. Enable for relevant regions.

(Skill cannot do console steps — instruct user.)

## 3. ConsentManager

```kotlin
class ConsentManager(private val activity: Activity) {

    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(activity)

    /**
     * Call early in launcher Activity. After [onComplete] fires (success or failure),
     * it is safe to call MobileAds.initialize().
     */
    fun gatherConsent(onComplete: (canRequestAds: Boolean) -> Unit) {
        val params = ConsentRequestParameters.Builder()
            // .setConsentDebugSettings(...) // see Debug section below
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                // Success — load and show form if required
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        Timber.w("Consent form error: ${formError.message}")
                    }
                    onComplete(consentInformation.canRequestAds())
                }
            },
            { requestError ->
                Timber.e("Consent request error: ${requestError.message}")
                // Fall back: respect previous decision via canRequestAds()
                onComplete(consentInformation.canRequestAds())
            },
        )
    }

    fun canRequestAds(): Boolean = consentInformation.canRequestAds()

    /** For "Privacy options" menu item (required for EU users to revoke). */
    fun isPrivacyOptionsRequired(): Boolean =
        consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptionsForm(onComplete: () -> Unit) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {
            onComplete()
        }
    }

    fun reset() {
        // For testing only
        consentInformation.reset()
    }
}
```

## 4. Wire into Launcher Activity

```kotlin
class LauncherActivity : ComponentActivity() {
    private var isMobileAdsInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val consentManager = ConsentManager(this)
        consentManager.gatherConsent { canRequestAds ->
            if (canRequestAds && !isMobileAdsInitialized) {
                initializeMobileAds()
            }
            // Proceed to main UI regardless — ads simply won't load if consent denied
        }

        // Don't block UI — initialize after timeout if consent slow
        if (consentManager.canRequestAds() && !isMobileAdsInitialized) {
            initializeMobileAds()
        }

        setContent { App() }
    }

    private fun initializeMobileAds() {
        if (isMobileAdsInitialized) return
        isMobileAdsInitialized = true
        MobileAds.initialize(this)
        // Trigger app open / interstitial preload
        get<AdRepository>().preloadInterstitial()
    }
}
```

## 5. Settings — Privacy Options Entry Point

Required: provide a button in Settings for users to revoke or change consent.

```kotlin
@Composable
fun SettingsScreen(consentManager: ConsentManager) {
    val isRequired = remember { consentManager.isPrivacyOptionsRequired() }
    if (isRequired) {
        ListItem(
            headlineContent = { Text("Privacy options") },
            modifier = Modifier.clickable {
                consentManager.showPrivacyOptionsForm {}
            },
        )
    }
}
```

## 6. Debug Settings (Test Geographies)

```kotlin
val debugSettings = ConsentDebugSettings.Builder(activity)
    .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
    .addTestDeviceHashedId(BuildConfig.UMP_TEST_DEVICE_HASH)
    .build()

val params = ConsentRequestParameters.Builder()
    .setConsentDebugSettings(debugSettings)
    .build()
```

Find `UMP_TEST_DEVICE_HASH` in logcat after first run:

```text
Use new ConsentDebugSettings.Builder().addTestDeviceHashedId("ABCDEF...")
```

## 7. ConsentStatus Reference

| Status | Meaning | Action |
|--------|---------|--------|
| `UNKNOWN` | Not yet requested | Call `requestConsentInfoUpdate` |
| `NOT_REQUIRED` | User outside regulated region | Proceed with ads |
| `REQUIRED` | Consent needed but not gathered | Show form |
| `OBTAINED` | User has made a choice | Check `canRequestAds()` |

## 8. Frequency of Form Display

UMP automatically tracks: shown once per consent change. To force re-prompt, call `consentInformation.reset()` (testing only).

## Pitfalls

1. **Calling `MobileAds.initialize()` before consent:** AdMob may serve non-personalized ads but UMP guidance says wait until `canRequestAds() == true`.
2. **Blocking app on consent:** Don't gate the entire UI. Show app immediately; ads load only when consent resolved.
3. **No privacy options entry point:** Required by AdMob policy. Suspension risk if missing for EU users.
4. **Forgetting `setTagForUnderAgeOfConsent`:** If you target children, set to `true` AND configure COPPA tagging.
5. **Form not appearing:** Check AdMob console — message must be published for the user's region.
