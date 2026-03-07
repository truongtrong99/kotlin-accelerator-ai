import org.gradle.api.Action
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport

/**
 * Convention plugin for JaCoCo code coverage.
 *
 * Replaces the script-based `apply(from = rootProject.file("gradle/jacoco-convention.gradle.kts"))`
 * with a proper convention plugin.
 *
 * Tasks created:
 *   - jacocoTestReport: Coverage report (XML + HTML)
 *   - jacocoVerification: Enforce coverage threshold (default 80%, override via jacocoMinCoverage property)
 */
class JacocoConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("jacoco")

            extensions.configure(JacocoPluginExtension::class.java, Action {
                toolVersion = JACOCO_VERSION
            })

            afterEvaluate {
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
                    if (libraryJar.exists()) zipTree(libraryJar).matching { exclude(JACOCO_EXCLUSIONS) } else files(),
                    if (featureJar.exists()) zipTree(featureJar).matching { exclude(JACOCO_EXCLUSIONS) } else files()
                )

                // Fallback: AGP 8 / app modules still use tmp/kotlin-classes
                val kotlinClasses = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
                    exclude(JACOCO_EXCLUSIONS)
                }

                val javaClasses = fileTree("${layout.buildDirectory.get()}/intermediates/javac/debug/classes") {
                    exclude(JACOCO_EXCLUSIONS)
                }

                val mainSrc = files(
                    "${project.projectDir}/src/main/java",
                    "${project.projectDir}/src/main/kotlin"
                )

                val executionDataFiles = fileTree(layout.buildDirectory.get()) {
                    include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
                }

                // Coverage report task
                tasks.register("jacocoTestReport", JacocoReport::class.java, Action {
                    dependsOn("testDebugUnitTest")

                    reports {
                        xml.required.set(true)
                        html.required.set(true)
                        csv.required.set(false)
                    }

                    classDirectories.setFrom(files(classesFromJars, kotlinClasses, javaClasses))
                    sourceDirectories.setFrom(mainSrc)
                    executionData.setFrom(executionDataFiles)
                })

                // Coverage verification task (default 80%, override via jacocoMinCoverage property)
                val threshold = project.findProperty("jacocoMinCoverage")?.toString()?.toBigDecimal()
                    ?: "0.80".toBigDecimal()

                tasks.register("jacocoVerification", JacocoCoverageVerification::class.java, Action {
                    dependsOn("testDebugUnitTest")

                    classDirectories.setFrom(files(classesFromJars, kotlinClasses, javaClasses))
                    executionData.setFrom(executionDataFiles)

                    violationRules {
                        rule {
                            element = "BUNDLE"
                            limit {
                                counter = "INSTRUCTION"
                                value = "COVEREDRATIO"
                                minimum = threshold
                            }
                        }
                    }
                })
            }
        }
    }

    companion object {
        const val JACOCO_VERSION = "0.8.12"

        val JACOCO_EXCLUSIONS = listOf(
            // Android generated
            "**/R.class",
            "**/R$*.class",
            "**/BuildConfig.*",
            "**/Manifest*.*",
            "**/*BuildConfig*.*",
            "android/**/*.*",

            // Test classes
            "**/*Test*.*",

            // DI (Dagger/Hilt/Koin)
            "**/di/**",
            "**/*Module*.*",
            "**/*_Factory*.*",
            "**/*\$ViewInjector*.*",
            "**/*\$ViewBinder*.*",
            "**/*_MembersInjector.class",
            "**/Dagger*Component*.*",
            "**/*Module_*Factory.class",
            "**/di/module/*",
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
            "**/*\$DefaultImpls*.*",
            "**/*\$Companion*.*",
            "**/*\$WhenMappings*.*",
            "**/*\$Creator*.*",
            "**/*\$inlined$*.*",
            "**/*\$sam$*.*",

            // Kotlin coroutines (suspend function state machines)
            "**/*\$suspendImpl*.*",
            "**/*\$\$inlined*.*",
            "**/continuation/**",

            // Compose UI layer excluded - 100% Compose UI per architecture
            "**/ui/**",
            "**/*Screen*.*",
            "**/*Route*.*",
            "**/*Preview*.*",
            "**/component/**",
            "**/theme/**",
            "**/popup/**",
            "**/dialog/**",
            "**/screen/**",
            "**/*Activity*.*",
            "**/*Fragment*.*",
            "**/*App*.*",

            // Jetpack Compose generated
            "**/*ComposableSingletons*.*",
            "**/ComposableLambda*.*",
            "**/*\$Composable*.*",
            "**/*Kt\$*.*",
            "**/*\$stableprop*.*",
            "**/*\$lambda*.*",

            // Interfaces, abstract base classes, simple delegators
            "**/usecase/UseCase.*",
            "**/usecase/FlowUseCase.*",
            "**/dispatchers/QzDispatchers.*",
            "**/dispatchers/QzDispatchersImpl.*",
            "**/navigation/FeatureNavigationRegistrar.*",
            "**/navigation/FeatureNavigationCallbacks.*",
            "**/navigation/FeatureNavigationProvider.*",
            "**/di/FeatureModuleInitializer.*",
            "**/*NavigationProvider.*"
        )
    }
}
