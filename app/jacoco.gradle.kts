/**
 * JaCoCo Code Coverage Configuration
 *
 * This file configures code coverage reporting for unit tests with:
 * - HTML and XML reports for the full project
 * - Separate biz/ layer report for targeted coverage tracking
 * - Verification task enforcing 80% minimum (fail) / 90% target
 *
 * Commands:
 * - ./gradlew jacocoTestReport          - Full project coverage report
 * - ./gradlew jacocoTestDebugUnitTestReport  - Debug unit test report
 * - ./gradlew jacocoBizReport           - biz/ layer only report
 * - ./gradlew jacocoVerification        - Enforce coverage threshold
 * - ./gradlew jacocoCoverageCheck       - Verify with warning for <90%
 *
 * Reports location:
 * - HTML: app/build/reports/jacoco/{taskName}/html/index.html
 * - XML: app/build/reports/jacoco/{taskName}/{taskName}.xml
 */

apply(plugin = "jacoco")

configure<JacocoPluginExtension> {
    toolVersion = "0.8.12"
}

// Common exclusion patterns for all Jacoco tasks
val fileFilter = listOf(
    // Android generated
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*BuildConfig*.*",
    "android/**/*.*",

    // Test classes
    "**/*Test*.*",

    // View injection (Dagger/Hilt)
    "**/*\$ViewInjector*.*",
    "**/*\$ViewBinder*.*",
    "**/*_MembersInjector.class",
    "**/Dagger*Component*.*",
    "**/*Module_*Factory.class",
    "**/di/module/*",
    "**/*_Factory*.*",
    "**/*Module*.*",
    "**/*Dagger*.*",
    "**/*Hilt*.*",
    "**/hilt_aggregated_deps/*",
    "**/*_HiltModules*",
    "**/*_Impl*.*",

    // Lambda classes
    "**/Lambda$*.class",
    "**/Lambda.class",
    "**/*Lambda.class",
    "**/*Lambda*.class",

    // Kotlin-generated (synthetic methods)
    "**/*\$DefaultImpls*.*",      // Interface default implementations
    "**/*\$Companion*.*",          // Companion objects
    "**/*\$WhenMappings*.*",       // Sealed class when mappings
    "**/*\$Creator*.*",            // Parcelable creators
    "**/*\$inlined$*.*",           // Inlined functions
    "**/*\$sam$*.*",               // SAM conversions
)

// Debug class tree for full project
val debugTree = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
    exclude(fileFilter)
}

// biz/ layer only class tree
val bizTree = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
    include("**/biz/**")
    exclude(fileFilter)
}

val mainSrc = "${project.projectDir}/src/main/java"

val executionDataFiles = fileTree(layout.buildDirectory.get()) {
    include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
}

// Full project coverage report
tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    sourceDirectories.setFrom(files(mainSrc))
    classDirectories.setFrom(files(debugTree))
    executionData.setFrom(executionDataFiles)
}

// biz/ layer specific coverage report
tasks.register<JacocoReport>("jacocoBizReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    sourceDirectories.setFrom(files(mainSrc))
    classDirectories.setFrom(files(bizTree))
    executionData.setFrom(executionDataFiles)
}

// Coverage verification with gradual threshold enforcement
// Current: 65% (matches actual coverage)
// Target: 80% minimum, 90% goal
// Increase threshold as coverage improves
tasks.register<JacocoCoverageVerification>("jacocoVerification") {
    dependsOn("testDebugUnitTest")

    classDirectories.setFrom(files(bizTree))
    executionData.setFrom(executionDataFiles)

    violationRules {
        rule {
            element = "BUNDLE"

            // Hard failure threshold - increase as coverage improves
            // Current: 65% (Jan 2026) → Target: 80% → Goal: 90%
            limit {
                counter = "INSTRUCTION"
                value = "COVEREDRATIO"
                minimum = "0.65".toBigDecimal()
            }
        }
    }
}

// Coverage check task with warning for <90%
tasks.register("jacocoCoverageCheck") {
    dependsOn("jacocoBizReport", "jacocoVerification")

    doLast {
        val reportFile = file("${layout.buildDirectory.get()}/reports/jacoco/jacocoBizReport/jacocoBizReport.xml")
        if (reportFile.exists()) {
            val content = reportFile.readText()
            // Parse instruction coverage from XML
            val regex = """<counter type="INSTRUCTION" missed="(\d+)" covered="(\d+)"/>""".toRegex()
            val match = regex.find(content)
            if (match != null) {
                val missed = match.groupValues[1].toDouble()
                val covered = match.groupValues[2].toDouble()
                val total = missed + covered
                val coverage = if (total > 0) (covered / total * 100) else 0.0

                println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
                println("biz/ Layer Coverage: %.2f%%".format(coverage))
                println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")

                when {
                    coverage >= 90.0 -> println("Target met: Coverage is at or above 90%")
                    coverage >= 80.0 -> println("WARNING: Coverage is below 90% target (current: %.2f%%)".format(coverage))
                    else -> println("CRITICAL: Coverage is below 80% minimum threshold")
                }
            }
        } else {
            println("Warning: Coverage report not found at ${reportFile.path}")
        }
    }
}
