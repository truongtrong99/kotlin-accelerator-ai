import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Action
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Convention plugin for Jetpack Compose.
 *
 * Applies:
 * - org.jetbrains.kotlin.plugin.compose
 * - Enables compose buildFeature
 */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.configure(CommonExtension::class.java, Action {
                buildFeatures.compose = true
            })
        }
    }
}
