plugins {
    alias(libs.plugins.aiquiz.android.feature)
    alias(libs.plugins.aiquiz.android.compose)
    alias(libs.plugins.aiquiz.jacoco)
    alias(libs.plugins.kotlinx.serialization)
}

android {
    namespace = "com.creative.aiquiz.feature.paywall"
}

dependencies {
    implementation(project(":app"))
    implementation(project(":core"))
    implementation(project(":theme"))
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":ui-components"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    implementation(libs.haze)
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.timber)

    // RevenueCat types (Offerings, Package) used in ViewModel
    implementation(libs.revenuecat.purchases)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
