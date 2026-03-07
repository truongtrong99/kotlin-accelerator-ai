plugins {
    alias(libs.plugins.aiquiz.android.feature)
    alias(libs.plugins.aiquiz.android.compose)
    alias(libs.plugins.aiquiz.jacoco)
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.creative.aiquiz.feature.settings"
}

dependencies {
    // Dynamic feature depends on app module
    implementation(project(":app"))

    // Internal modules
    implementation(project(":core"))
    implementation(project(":theme"))
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":ui-components"))

    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // Lifecycle
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Effects
    implementation(libs.haze)

    // Images
    implementation(libs.coil.compose)

    // Immutable collections
    implementation(libs.kotlinx.collections.immutable)

    // Logging
    implementation(libs.timber)

    debugImplementation(libs.androidx.compose.ui.tooling)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
