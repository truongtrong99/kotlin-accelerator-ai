/**
 * Shared JaCoCo Configuration for Android Modules
 *
 * Requirements: AGP 7.0+, Gradle 7.4+
 *
 * Apply in module build.gradle.kts:
 *   apply(from = rootProject.file("gradle/jacoco-convention.gradle.kts"))
 *
 * Tasks created:
 *   - jacocoTestReport: Coverage report (XML + HTML)
 *   - jacocoVerification: Enforce 80% coverage threshold
 *
 * Reports location:
 *   - HTML: {module}/build/reports/jacoco/jacocoTestReport/html/
 *   - XML: {module}/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml
 */

import org.gradle.testing.jacoco.tasks.JacocoReport
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification

// Import shared JaCoCo configuration
apply(from = rootProject.file("gradle/jacoco-shared.gradle.kts"))

apply(plugin = "jacoco")

configure<JacocoPluginExtension> {
    toolVersion = extra["jacocoVersion"] as String
}

@Suppress("UNCHECKED_CAST")
val jacocoExclusions = extra["jacocoExclusions"] as List<String>

afterEvaluate {
    // Check if this is an Android project by looking for android extension
    val hasAndroid = extensions.findByName("android") != null

    if (!hasAndroid) {
        logger.warn("JaCoCo convention: ${project.name} is not an Android module, skipping JaCoCo setup")
        return@afterEvaluate
    }

    // AGP 9: library modules use runtime_library_classes_jar
    val libraryJar = file("${layout.buildDirectory.get()}/intermediates/runtime_library_classes_jar/debug/bundleLibRuntimeToJarDebug/classes.jar")

    // AGP 9: dynamic feature modules use runtime_app_classes_jar
    val featureJar = file("${layout.buildDirectory.get()}/intermediates/runtime_app_classes_jar/debug/bundleDebugClassesToRuntimeJar/classes.jar")

    // Collect classes from available JAR files
    val classesFromJars = files().from(
        if (libraryJar.exists()) zipTree(libraryJar).matching { exclude(jacocoExclusions) } else files(),
        if (featureJar.exists()) zipTree(featureJar).matching { exclude(jacocoExclusions) } else files()
    )

    // Fallback: AGP 8 / app modules still use tmp/kotlin-classes
    val kotlinClasses = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
        exclude(jacocoExclusions)
    }

    val javaClasses = fileTree("${layout.buildDirectory.get()}/intermediates/javac/debug/classes") {
        exclude(jacocoExclusions)
    }

    val mainSrc = files(
        "${project.projectDir}/src/main/java",
        "${project.projectDir}/src/main/kotlin"
    )

    val executionDataFiles = fileTree(layout.buildDirectory.get()) {
        include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
    }

    // Coverage report task
    tasks.register<JacocoReport>("jacocoTestReport") {
        dependsOn("testDebugUnitTest")

        reports {
            xml.required.set(true)
            html.required.set(true)
            csv.required.set(false)
        }

        classDirectories.setFrom(files(classesFromJars, kotlinClasses, javaClasses))
        sourceDirectories.setFrom(mainSrc)
        executionData.setFrom(executionDataFiles)
    }

    // Coverage verification task (80% threshold per validation)
    tasks.register<JacocoCoverageVerification>("jacocoVerification") {
        dependsOn("testDebugUnitTest")

        classDirectories.setFrom(files(classesFromJars, kotlinClasses, javaClasses))
        executionData.setFrom(executionDataFiles)

        violationRules {
            rule {
                element = "BUNDLE"
                limit {
                    counter = "INSTRUCTION"
                    value = "COVEREDRATIO"
                    minimum = "0.80".toBigDecimal()
                }
            }
        }
    }
}
