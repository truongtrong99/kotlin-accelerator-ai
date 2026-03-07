plugins {
    alias(libs.plugins.aiquiz.android.library)
}

// Task to encode secrets - only runs when local.properties changes or secrets.cpp missing (clean build)
val encodeSecrets by tasks.registering(Exec::class) {
    description = "Encode secrets from local.properties into native library"
    group = "build"
    workingDir = rootProject.projectDir

    // Cross-platform Python command detection
    val isWindows = System.getProperty("os.name").lowercase().contains("windows")
    if (isWindows) {
        // Windows: try 'python' first (Python 3 on Windows is typically just 'python')
        commandLine("cmd", "/c", "python", "scripts/encode-secrets.py")
    } else {
        // macOS/Linux: use 'python3'
        commandLine("python3", "scripts/encode-secrets.py")
    }

    // Gradle up-to-date checking: input = local.properties, output = secrets.cpp
    inputs.file(rootProject.file("local.properties")).optional()
    outputs.file(file("src/main/cpp/secrets.cpp"))

    // Skip if local.properties doesn't exist
    onlyIf {
        rootProject.file("local.properties").exists()
    }
}

// Hook into native build - run encodeSecrets before CMake configuration
tasks.matching { it.name.contains("configureCMake") || it.name.contains("generateJsonModel") }.configureEach {
    dependsOn(encodeSecrets)
}

android {
    namespace = "com.creative.aiquiz.secrets"

    defaultConfig {
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "4.1.2"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
}
