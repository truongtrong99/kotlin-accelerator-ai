plugins {
    alias(libs.plugins.kta.android.library)
    alias(libs.plugins.kta.android.compose)
    alias(libs.plugins.kta.jacoco)
}

android {
    namespace = "com.creative.kta.theme"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
}
