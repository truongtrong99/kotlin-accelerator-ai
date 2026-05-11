plugins {
    alias(libs.plugins.kta.android.library)
    alias(libs.plugins.kta.jacoco)
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.creative.kta.domain"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
    }
}

dependencies {
    // Module dependencies
    implementation(project(":core"))
    implementation(project(":secrets"))

    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.workmanager)

    // WorkManager (for notifications)
    implementation(libs.work.runtime)

    // Timber
    implementation(libs.timber)

    // RevenueCat (domain use cases reference RC types via SubscriptionService)
    implementation(libs.revenuecat.purchases)

    // Domain-facing shared models
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.collections.immutable)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
