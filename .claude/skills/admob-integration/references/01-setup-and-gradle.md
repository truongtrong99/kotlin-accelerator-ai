# 01 — SDK Setup, Gradle, Manifest, ProGuard

**Coordinates:**
- AdMob SDK: `com.google.android.gms:play-services-ads`
- UMP/GDPR: `com.google.android.ump:user-messaging-platform`
- Min API: 23+ required by SDK

## 0. Discover Project Conventions FIRST

Before adding any dependency, inspect the project to choose a compatible version. NEVER hardcode versions in this skill — let the project's existing setup drive the choice.

```bash
# 1. Check for version catalog
find . -name "libs.versions.toml" -not -path "*/build/*" -not -path "*/.gradle/*"

# 2. Check existing dep style (catalog vs string vs BOM)
grep -rE "play-services-ads|user-messaging-platform" --include="*.kts" --include="*.gradle" --include="*.toml"

# 3. Discover compileSdk / minSdk / Kotlin / AGP versions
grep -E "compileSdk|minSdk|kotlin\b|agp\b" gradle/libs.versions.toml build.gradle.kts app/build.gradle.kts 2>/dev/null
```

Decision rules:
1. **If project uses `libs.versions.toml`** → add to catalog, reference via `libs.xxx`. Match style of existing entries.
2. **If project uses a Firebase BOM** and AdMob is bundled with Google Play services → align AdMob with that ecosystem (no BOM exists for play-services-ads alone).
3. **If project uses string deps in `build.gradle.kts`** → keep that style.
4. **Pick the latest stable** play-services-ads version compatible with the project's `compileSdk` and Kotlin version. Verify via [release notes](https://developers.google.com/admob/android/rel-notes) at integration time. UMP version chosen the same way.
5. **Alignment matters:** play-services-ads pulls in transitive Google Play services. If project pins specific `play-services-*` versions, ensure no conflict — Gradle will print warnings.

## 1. Gradle Dependency — Match Project Style

**Style A — Version catalog (preferred when `libs.versions.toml` exists):**

`gradle/libs.versions.toml`:

```toml
[versions]
playServicesAds = "PICK_LATEST_STABLE"        # see release notes
userMessagingPlatform = "PICK_LATEST_STABLE"

[libraries]
play-services-ads = { module = "com.google.android.gms:play-services-ads", version.ref = "playServicesAds" }
user-messaging-platform = { module = "com.google.android.ump:user-messaging-platform", version.ref = "userMessagingPlatform" }
```

`:ads/build.gradle.kts`:

```kotlin
dependencies {
    implementation(libs.play.services.ads)
    implementation(libs.user.messaging.platform) // EU/UK distribution
}
```

**Style B — Inline strings (only if project already uses this style):**

```kotlin
dependencies {
    implementation("com.google.android.gms:play-services-ads:PICK_LATEST_STABLE")
    implementation("com.google.android.ump:user-messaging-platform:PICK_LATEST_STABLE")
}
```

Replace `PICK_LATEST_STABLE` only after running the discovery steps above.

## 2. AndroidManifest.xml

In `:app/src/main/AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <!-- Optional. Only if you need precise location for ads -->
    <!-- <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" /> -->

    <application ...>
        <!-- AdMob App ID — REQUIRED. App crashes on launch if missing. -->
        <meta-data
            android:name="com.google.android.gms.ads.APPLICATION_ID"
            android:value="@string/admob_application_id" />

        <!-- AD_SERVICES_CONFIG required for SDK v23+ on Android API 33+ -->
        <meta-data
            android:name="android.adservices.AD_SERVICES_CONFIG"
            android:resource="@xml/gma_ad_services_config"
            tools:replace="android:resource" />
    </application>
</manifest>
```

`res/values/strings.xml`:

```xml
<resources>
    <!-- Use Google test app ID in debug, real ID in release via product flavors or build types -->
    <string name="admob_application_id" translatable="false">ca-app-pub-3940256099942544~3347511713</string>
</resources>
```

## 3. AD_SERVICES_CONFIG

`res/xml/gma_ad_services_config.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<ad-services-config>
    <topics-api allowAllToAccess="true" />
    <attribution-api allowAllToAccess="true" />
    <custom-audiences-api allowAllToAccess="true" />
    <protected-signals-api allowAllToAccess="true" />
    <ad-selection-api allowAllToAccess="true" />
</ad-services-config>
```

## 4. ProGuard / R8 Rules

`proguard-rules.pro`:

```proguard
# Google Mobile Ads SDK
-keep class com.google.android.gms.ads.** { public *; }
-keep class com.google.android.gms.common.** { public *; }
-keep class com.google.android.ump.** { *; }
-keepnames class com.google.android.gms.ads.identifier.**
-dontwarn com.google.android.gms.**

# Mediation adapters (if used)
-keep public class com.google.ads.mediation.* { public *; }
```

## 5. Initialize MobileAds

In `:app/src/main/.../App.kt`:

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // For EU/UK: call ConsentManager FIRST, then initialize on consent resolved.
        // See references/09-ump-consent-gdpr.md
        MobileAds.initialize(this) { initStatus ->
            initStatus.adapterStatusMap.forEach { (adapter, status) ->
                Timber.d("AdMob adapter $adapter: ${status.initializationState}")
            }
        }

        // Register test devices in debug builds
        if (BuildConfig.DEBUG) {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder()
                    .setTestDeviceIds(BuildConfig.TEST_DEVICE_IDS.toList())
                    .build()
            )
        }
    }
}
```

## 6. BuildConfig Pattern (Test vs Production Ad Units)

`:app/build.gradle.kts`:

```kotlin
android {
    buildFeatures { buildConfig = true }

    defaultConfig {
        // Google's official test ad unit IDs (safe for debug)
        buildConfigField("String", "ADMOB_BANNER", "\"ca-app-pub-3940256099942544/9214589741\"")
        buildConfigField("String", "ADMOB_INTERSTITIAL", "\"ca-app-pub-3940256099942544/1033173712\"")
        buildConfigField("String", "ADMOB_REWARDED", "\"ca-app-pub-3940256099942544/5224354917\"")
        buildConfigField("String", "ADMOB_NATIVE", "\"ca-app-pub-3940256099942544/2247696110\"")
        buildConfigField("String", "ADMOB_APP_OPEN", "\"ca-app-pub-3940256099942544/9257395921\"")
        buildConfigField("String[]", "TEST_DEVICE_IDS", "new String[]{}")
    }

    buildTypes {
        release {
            // Override with REAL ad unit IDs in release
            buildConfigField("String", "ADMOB_BANNER", "\"${properties["admob.banner"]}\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL", "\"${properties["admob.interstitial"]}\"")
            buildConfigField("String", "ADMOB_REWARDED", "\"${properties["admob.rewarded"]}\"")
            buildConfigField("String", "ADMOB_NATIVE", "\"${properties["admob.native"]}\"")
            buildConfigField("String", "ADMOB_APP_OPEN", "\"${properties["admob.appOpen"]}\"")
        }
    }
}
```

`local.properties` (gitignored):

```properties
admob.banner=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
admob.interstitial=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
admob.rewarded=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
admob.native=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
admob.appOpen=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
```

## 7. Verification

```bash
./gradlew :ads:compileDebugKotlin   # Compile :ads module
./gradlew :app:assembleDebug         # Full debug APK
./gradlew :app:assembleRelease       # Verify release ad units wired
```

## Common Setup Errors

| Symptom | Cause | Fix |
|---------|-------|-----|
| App crashes on launch with `IllegalStateException` mentioning AdMob | Missing `APPLICATION_ID` meta-data | Add `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" .../>` |
| Manifest merger fails on `AD_SERVICES_CONFIG` | Other library declares same meta-data | Add `tools:replace="android:resource"` |
| Test ads show in production | Forgot to override `buildConfigField` in `release` block | Use product flavors or release-only `buildConfigField` |
