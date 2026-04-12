plugins {
    alias(libs.plugins.aiquiz.android.library)
    alias(libs.plugins.aiquiz.jacoco)
}

android {
    namespace = "com.creative.aiquiz.domain"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    // Module dependencies
    implementation(project(":core"))
    implementation(project(":data"))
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

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
