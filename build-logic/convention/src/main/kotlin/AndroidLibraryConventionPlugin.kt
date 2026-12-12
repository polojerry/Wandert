import com.android.build.api.dsl.LibraryExtension
import com.wandert.convention.configureAndroid
import com.wandert.convention.configureDetekt
import com.wandert.convention.configureSpotless
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** An Android library module with the shared SDK levels, Android Lint, Spotless and detekt. */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("com.android.library")
            pluginManager.apply("com.wandert.convention.android.lint")
            configureSpotless()
            configureDetekt()
            extensions.configure<LibraryExtension> { configureAndroid() }
        }
}
