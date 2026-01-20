# Build Configuration Scout Report
**Date:** 2026-01-22 | **Project:** AI Quiz (Android)

## 1. SDK & Language Versions

| Component | Version |
|-----------|---------|
| **Kotlin** | 2.3.0 |
| **AGP** | 8.13.2 |
| **Compose BOM** | 2025.12.01 |
| **Min SDK** | 26 |
| **Target/Compile SDK** | 36 |
| **JVM Target** | 17 |

**Key:** Kotlin 2.3.0 with latest Compose & AGP 8.13.2 provides modern language features & fast build times.

---

## 2. Core Dependencies

### DI & State Management
- **Koin**: 4.1.1 (BOM pattern) → `koin-core`, `koin-android`, `koin-androidx-compose`, `koin-androidx-workmanager`
- **Coroutines**: 1.10.2

### Backend & Network
- **Supabase**: 3.2.6 (BOM) → `postgrest-kt`, `auth-kt`
- **Ktor**: 3.3.3 (Android client)
- **KotlinX Serialization**: 1.9.0 (JSON)

### Storage
- **DataStore**: 1.2.0 (preferences & core)
- **Multiplatform Settings**: 1.3.0 (Supabase session persistence)

### UI (Jetpack Compose)
- **Compose Material3**: 1.4.0
- **Material**: 1.10.0
- **Navigation Compose**: 2.9.6
- **Haze**: 1.7.1 (blur/frosted glass effects)
- **Coil**: 3.3.0 (image loading + OkHttp)
- **Slide-to-Unlock**: 1.0.2

### Auth & Google Sign-In
- **Credentials**: 1.5.0
- **Google ID**: 1.1.1
- **Play Services Auth**: 21.4.0

### Background Work
- **WorkManager**: 2.11.0

### Other
- **Timber**: 5.0.1 (logging)
- **SplashScreen API**: 1.0.1

### Testing
- **JUnit**: 4.13.2
- **MockK**: 1.14.7
- **Turbine**: 1.2.1 (Flow testing)
- **Koin Test**: 4.1.1 (+ JUnit4)

---

## 3. Build Variants & Signing

### Debug Build
- `enableUnitTestCoverage = true`
- Notification delay: **5 seconds** (for testing)

### Release Build
- Minify: **disabled** (`isMinifyEnabled = false`)
- ProGuard rules applied
- Notification delay: **0ms** (calculated to 8 PM at runtime)
- **Conditional signing** via environment vars:
  - `KEYSTORE_PATH` (default: `keystore/release.keystore`)
  - `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
  - Only applies signing if `KEYSTORE_PASSWORD` env var exists

### NDK ABI Filters
`arm64-v8a`, `armeabi-v7a`, `x86_64` (3 architectures)

---

## 4. NDK/CMake Integration for Secrets

### Architecture
```
encode-secrets.py (Python)
  ↓ (reads local.properties)
  ↓ (generates XOR-encoded C++)
  ↓ (dependency hook in build.gradle.kts)
JNI Bridge (NativeSecretBridge.kt)
  ↓ (calls native methods)
secrets.cpp (compiled native library)
  ↓ (decodes at runtime via JNI)
```

### Build Task: `encodeSecrets`
- **Trigger:** Gradle's `configureCMake` or `generateJsonModel` phases
- **Condition:** Runs only if `local.properties` exists
- **Action:** Python script generates/updates `app/src/main/cpp/secrets.cpp`

### Secret Encoding Scheme
**XOR Obfuscation** (not encryption):
- Random 16-byte XOR key generated per build
- Three secrets encoded: Supabase URL, Supabase Key, Google Client ID
- Decoded at runtime in native code via `xorDecode()` function
- JNI exports 3 functions:
  - `getSupabaseUrl()`
  - `getSupabaseKey()`
  - `getGoogleClientId()`

### CMake Config
- **Minimum version:** 4.1.2
- **Library name:** `aiquiz-secrets` (SHARED)
- **Links:** `android`, `log`
- **Source:** `secrets.cpp` (auto-generated, 50 lines template)

### Secrets File Structure
- **JNI Package:** `com.creative.aiquiz.biz.service.secret`
- **JNI Class:** `NativeSecretBridge`
- **Function naming:** `Java_{package}_{class}_{method}`

---

## 5. Custom Build Tasks

### `encodeSecrets` (Exec)
Runs `python3 scripts/encode-secrets.py` before native compilation.
- Input: `local.properties` (required)
- Output: `app/src/main/cpp/secrets.cpp` (auto-generated)
- **Pre-check:** Only executes if `local.properties` exists

### `jacocoTestReport`
- Full project unit test coverage (HTML + XML)
- Excludes: Android generated, test classes, DI modules, lambda, Kotlin synthetic
- Command: `./gradlew jacocoTestReport`

### `jacocoBizReport`
- Business logic layer (`biz/`) coverage only
- Command: `./gradlew jacocoBizReport`

### `jacocoVerification`
- Hard threshold: **65% minimum** (current, Jan 2026)
- Target: 80% → Goal: 90%
- Fails build if below 65%
- Command: `./gradlew jacocoVerification`

### `jacocoCoverageCheck`
- Runs both `jacocoBizReport` + `jacocoVerification`
- Prints coverage summary with color-coded warnings
- Command: `./gradlew jacocoCoverageCheck`

**Reports location:** `app/build/reports/jacoco/{taskName}/`

---

## 6. Build Configuration Files

| File | Purpose |
|------|---------|
| `app/build.gradle.kts` | App module config (94 lines) |
| `build.gradle.kts` | Project-level plugins |
| `settings.gradle.kts` | Dependency resolution + module config |
| `gradle/libs.versions.toml` | Version catalog (109 lines) |
| `app/jacoco.gradle.kts` | Code coverage config (174 lines) |
| `scripts/encode-secrets.py` | Secret encoding script (170 lines) |
| `app/src/main/cpp/CMakeLists.txt` | NDK build config (10 lines) |
| `app/src/main/cpp/secrets.cpp` | Auto-generated native secrets (50 lines) |

---

## 7. Build Features Enabled

```kotlin
buildFeatures {
    compose = true        // 100% Compose UI
    buildConfig = true    // BuildConfig generation (notification delays)
    externalNativeBuild = true  // CMake integration
}
```

---

## Summary

- **Modern stack:** Kotlin 2.3.0 + Compose 2025.12.01 + Koin 4.1.1
- **Security:** XOR-obfuscated secrets in NDK native library (auto-encoded via Python)
- **Flexible signing:** Environment-based keystore config (optional in release)
- **Coverage tracking:** Gradual threshold enforcement (65% → 80% → 90%)
- **Build hooks:** Python script auto-generates C++ code before native compilation

---

## Related Files
- Architecture: `/docs/system-architecture.md`
- Code standards: `/docs/code-standards.md`
- CLAUDE.md: Build commands reference
