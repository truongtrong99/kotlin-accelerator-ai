import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.aiquiz.jacoco)
    alias(libs.plugins.aiquiz.detekt)
}

val localProps = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) load(localFile.inputStream())
}

// Premium gate kill-switch. Default false — premium features hidden entirely.
// Set `premium.gate.enabled=true` in local.properties to enable.
val premiumGateEnabled = (localProps["premium.gate.enabled"] as? String)?.toBoolean() ?: false
val dailyChallengeEnabled = (localProps["daily.challenge.enabled"] as? String)?.toBoolean() ?: false
val revenuecatApiKey = localProps["revenuecat.api.key"] as? String ?: ""

// App module uses 65% threshold (mostly UI wiring, navigation, DI glue)
extra["jacocoMinCoverage"] = "0.65"

android {
    namespace = "com.creative.aiquiz"
    compileSdk = 36

    // Declare dynamic feature modules (install-time delivery)
    dynamicFeatures += setOf(
        ":feature:game",
        ":feature:menu",
        ":feature:paywall"
    )

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_PATH") ?: "keystore/release.keystore")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS") ?: "release-key"
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }

    defaultConfig {
        applicationId = "com.creative.aiquiz"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
            buildConfigField("String", "REVENUECAT_API_KEY",
                "\"$revenuecatApiKey\"")
            buildConfigField("boolean", "PREMIUM_GATE_ENABLED", "$premiumGateEnabled")
            buildConfigField("boolean", "DAILY_CHALLENGE_ENABLED", "$dailyChallengeEnabled")
        }
        release {
            buildConfigField("String", "REVENUECAT_API_KEY",
                "\"$revenuecatApiKey\"")
            buildConfigField("boolean", "PREMIUM_GATE_ENABLED", "$premiumGateEnabled")
            buildConfigField("boolean", "DAILY_CHALLENGE_ENABLED", "$dailyChallengeEnabled")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (System.getenv("KEYSTORE_PASSWORD") != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Internal modules (library modules only - feature modules are dynamic)
    implementation(project(":core"))
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":secrets"))
    api(project(":theme"))
    api(project(":ui-components"))
    // Feature modules are now dynamic features - no direct dependency needed

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.text.google.fonts)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)

    // DataStore for persistent storage
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.datastore.core)

    // Koin for Dependency Injection
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.koin.androidx.workmanager)

    implementation(libs.androidx.compose.material)

    implementation(libs.haze)
    implementation(libs.haze.materials)

    implementation(libs.compose.slidetounlock)

    // RevenueCat (needed in App.kt for Purchases.configure)
    implementation(libs.revenuecat.purchases)
    
    // Timber for logging
    implementation(libs.timber)
    
    // Supabase Backend (using BOM)
    implementation(platform(libs.supabase.bom))
    implementation(libs.supabase.postgrest)
    implementation(libs.supabase.auth)
    implementation(libs.ktor.client.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.multiplatform.settings)
    
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    // WorkManager for background sync
    implementation(libs.work.runtime)

    // SplashScreen API for cold start
    implementation(libs.androidx.splashscreen)

    // Firebase (using BOM)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.config)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.koin.test)
    testImplementation(libs.koin.test.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}