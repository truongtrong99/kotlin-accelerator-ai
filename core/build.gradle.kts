plugins {
    alias(libs.plugins.aiquiz.android.library)
    alias(libs.plugins.aiquiz.jacoco)
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.creative.aiquiz.core"

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)

    // Navigation (api so consumers can use route classes and NavGraphBuilder)
    api(libs.androidx.navigation.compose)
    api(libs.kotlinx.serialization.json)

    // Splash screen (theme XML uses splashscreen attrs)
    implementation(libs.androidx.splashscreen)

    // Logging
    implementation(libs.timber)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
