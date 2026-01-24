# Dynamic Feature Module Structure

Complete file templates for creating a new dynamic feature module.

## 1. build.gradle.kts

```kotlin
plugins {
    alias(libs.plugins.android.dynamic.feature)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.creative.aiquiz.feature.{name}"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Dynamic feature depends on app module
    implementation(project(":app"))

    // Internal modules
    implementation(project(":core"))
    implementation(project(":data"))
    implementation(project(":domain"))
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

    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Logging
    implementation(libs.timber)

    debugImplementation(libs.androidx.compose.ui.tooling)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

## 2. AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:dist="http://schemas.android.com/apk/distribution">

    <dist:module
        dist:instant="false"
        dist:title="@string/title_{name}">
        <dist:delivery>
            <dist:install-time />
        </dist:delivery>
        <dist:fusing dist:include="true" />
    </dist:module>

</manifest>
```

## 3. DI Module ({Name}FeatureModule.kt)

```kotlin
package com.creative.aiquiz.feature.{name}.di

import com.creative.aiquiz.core.di.FeatureModuleInitializer
import com.creative.aiquiz.feature.{name}.viewmodel.{Name}ViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val {name}FeatureModule = module {
    viewModel {
        {Name}ViewModel()
    }
}

class {Name}FeatureInitializer : FeatureModuleInitializer {
    override val koinModules: List<Module> = listOf({name}FeatureModule)
}
```

## 4. Navigation Provider ({Name}NavigationProvider.kt)

```kotlin
package com.creative.aiquiz.feature.{name}.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.creative.aiquiz.core.navigation.FeatureNavigationCallbacks
import com.creative.aiquiz.core.navigation.FeatureNavigationProvider
import com.creative.aiquiz.core.navigation.{Name}RouteData
import com.creative.aiquiz.core.navigation.FeatureNavigationRegistrar
import com.creative.aiquiz.feature.{name}.screen.{Name}Route

class {Name}NavigationProvider : FeatureNavigationProvider {
    override val featureNavigationRegistrar: FeatureNavigationRegistrar =
        object : FeatureNavigationRegistrar {
            override fun NavGraphBuilder.registerComposable(
                callbacks: FeatureNavigationCallbacks
            ) {
                composable<{Name}RouteData> {
                    {Name}Route(
                        modifier = Modifier.fillMaxSize(),
                        onNavigateBack = callbacks::navigateBack,
                    )
                }
            }
        }
}
```

## 5. strings.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="title_{name}">{Display Name}</string>
</resources>
```
