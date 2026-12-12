import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.Lint
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Android Lint with warnings as errors, for Android modules and (via com.android.lint) JVM modules. */
class AndroidLintConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            when {
                pluginManager.hasPlugin("com.android.application") -> {
                    extensions.configure<ApplicationExtension> { lint { configure() } }
                }
                pluginManager.hasPlugin("com.android.library") -> {
                    extensions.configure<LibraryExtension> { lint { configure() } }
                }
                else -> {
                    pluginManager.apply("com.android.lint")
                    extensions.configure<Lint> { configure() }
                }
            }
        }
    }

    private fun Lint.configure() {
        abortOnError = true
        warningsAsErrors = true
        checkDependencies = true
        // Version bumps are handled deliberately, not by failing the build when a new
        // release appears. ObsoleteLintCustomCheck is about third-party lint jars.
        disable +=
            setOf(
                "AndroidGradlePluginVersion",
                "GradleDependency",
                "NewerVersionAvailable",
                "ObsoleteLintCustomCheck",
            )
    }
}
