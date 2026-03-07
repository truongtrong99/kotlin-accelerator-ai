plugins {
    alias(libs.plugins.aiquiz.android.library)
    alias(libs.plugins.aiquiz.android.compose)
    alias(libs.plugins.aiquiz.jacoco)
}

android {
    namespace = "com.creative.aiquiz.ui.components"
}

dependencies {
    // Internal modules
    api(project(":theme"))
    implementation(project(":core"))
    implementation(project(":data"))

    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.compose.ui.text.google.fonts)

    // Image loading
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Effects
    implementation(libs.haze)
    implementation(libs.haze.materials)

    // Logging
    implementation(libs.timber)

    // Immutable collections
    implementation(libs.kotlinx.collections.immutable)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
