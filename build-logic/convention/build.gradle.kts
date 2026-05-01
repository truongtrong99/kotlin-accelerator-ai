plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "kta.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "kta.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidCompose") {
            id = "kta.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("jacocoConvention") {
            id = "kta.jacoco"
            implementationClass = "JacocoConventionPlugin"
        }
        register("detektConvention") {
            id = "kta.detekt"
            implementationClass = "DetektConventionPlugin"
        }
    }
}
