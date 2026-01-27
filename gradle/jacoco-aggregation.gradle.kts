/**
 * JaCoCo Aggregation for Multi-Module Project
 *
 * Usage: ./gradlew jacocoTestReportAll
 * Reports: build/reports/jacoco/all/html/index.html
 */

import org.gradle.testing.jacoco.tasks.JacocoReport

// Import shared JaCoCo configuration
apply(from = rootProject.file("gradle/jacoco-shared.gradle.kts"))

apply(plugin = "jacoco")

configure<JacocoPluginExtension> {
    toolVersion = extra["jacocoVersion"] as String
}

val coverageModules = listOf(
    ":core", ":data", ":domain", ":theme", ":ui-components",
    ":feature:game", ":feature:menu", ":feature:settings", ":feature:leaderboard", ":app"
)

@Suppress("UNCHECKED_CAST")
val jacocoExclusions = extra["jacocoExclusions"] as List<String>

tasks.register<JacocoReport>("jacocoTestReportAll") {
    group = "verification"
    description = "Generates aggregated JaCoCo coverage report for all modules"

    coverageModules.forEach { dependsOn("$it:testDebugUnitTest") }

    reports {
        xml.required.set(true)
        xml.outputLocation.set(file("${layout.buildDirectory.get()}/reports/jacoco/all/jacocoTestReportAll.xml"))
        html.required.set(true)
        html.outputLocation.set(file("${layout.buildDirectory.get()}/reports/jacoco/all/html"))
        csv.required.set(false)
    }

    val execFiles = coverageModules.map { project(it) }.map { p ->
        fileTree(p.layout.buildDirectory.get()) {
            include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
        }
    }
    executionData.setFrom(files(execFiles))

    // AGP 9: collect classes from JARs (library and dynamic feature modules)
    val classFiles = coverageModules.map { project(it) }.flatMap { p ->
        val libraryJar = file("${p.layout.buildDirectory.get()}/intermediates/runtime_library_classes_jar/debug/bundleLibRuntimeToJarDebug/classes.jar")
        val featureJar = file("${p.layout.buildDirectory.get()}/intermediates/runtime_app_classes_jar/debug/bundleDebugClassesToRuntimeJar/classes.jar")
        val kotlinClasses = fileTree("${p.layout.buildDirectory.get()}/tmp/kotlin-classes/debug") { exclude(jacocoExclusions) }
        listOfNotNull(
            if (libraryJar.exists()) zipTree(libraryJar).matching { exclude(jacocoExclusions) } else null,
            if (featureJar.exists()) zipTree(featureJar).matching { exclude(jacocoExclusions) } else null,
            kotlinClasses
        )
    }
    classDirectories.setFrom(files(classFiles))

    val srcDirs = coverageModules.map { project(it) }.flatMap { p ->
        listOf("${p.projectDir}/src/main/java", "${p.projectDir}/src/main/kotlin")
    }
    sourceDirectories.setFrom(files(srcDirs))
}

tasks.register("jacocoReportAll") {
    group = "verification"
    description = "Runs jacocoTestReport for all modules and generates aggregated report"
    coverageModules.forEach { dependsOn("$it:jacocoTestReport") }
    dependsOn("jacocoTestReportAll")
}
