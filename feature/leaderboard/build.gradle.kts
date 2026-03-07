plugins {
    alias(libs.plugins.aiquiz.android.feature)
    alias(libs.plugins.aiquiz.android.compose)
    alias(libs.plugins.aiquiz.jacoco)
}

android {
    namespace = "com.creative.aiquiz.feature.leaderboard"
}

dependencies {
    // Dynamic feature depends on app module
    implementation(project(":app"))

    // Internal modules
    implementation(project(":core"))
    implementation(project(":theme"))
    implementation(project(":ui-components"))

    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Image loading
    implementation(libs.coil.compose)

    // Effects
    implementation(libs.haze)

    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
