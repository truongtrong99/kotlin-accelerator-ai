plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "aiquiz.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "aiquiz.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidCompose") {
            id = "aiquiz.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("jacocoConvention") {
            id = "aiquiz.jacoco"
            implementationClass = "JacocoConventionPlugin"
        }
    }
}
