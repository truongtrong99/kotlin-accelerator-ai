plugins {
    alias(libs.plugins.aiquiz.android.library)
    alias(libs.plugins.aiquiz.android.compose)
    alias(libs.plugins.aiquiz.jacoco)
}

android {
    namespace = "com.creative.aiquiz.theme"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.compose.material3)
}
