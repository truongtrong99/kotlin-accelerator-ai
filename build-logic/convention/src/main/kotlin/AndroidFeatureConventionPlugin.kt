import com.android.build.api.dsl.DynamicFeatureExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Convention plugin for Android dynamic feature modules.
 *
 * Applies:
 * - com.android.dynamic-feature plugin
 * - Shared compileSdk, minSdk, Java 17, Kotlin JVM 17
 * - enableUnitTestCoverage for debug builds
 *
 * Note: Kotlin configuration relies on AGP's built-in Kotlin support
 * (android.builtInKotlin=true in gradle.properties).
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.dynamic-feature")
            pluginManager.apply(DetektConventionPlugin::class.java)

            extensions.configure<DynamicFeatureExtension> {
                compileSdk = 36

                defaultConfig {
                    minSdk = 26
                }

                buildTypes {
                    getByName("debug") {
                        enableUnitTestCoverage = true
                    }
                }

                compileOptions {
                    sourceCompatibility = org.gradle.api.JavaVersion.VERSION_17
                    targetCompatibility = org.gradle.api.JavaVersion.VERSION_17
                }
            }

            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
                }
            }
        }
    }
}
