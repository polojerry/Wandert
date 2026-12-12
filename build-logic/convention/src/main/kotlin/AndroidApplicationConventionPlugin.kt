import com.android.build.api.dsl.ApplicationExtension
import com.wandert.convention.configureAndroid
import com.wandert.convention.configureDetekt
import com.wandert.convention.configureSpotless
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** The app module: Android application with the shared SDK levels, Android Lint, Spotless and detekt. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("com.android.application")
            pluginManager.apply("com.wandert.convention.android.lint")
            configureSpotless()
            configureDetekt()
            extensions.configure<ApplicationExtension> {
                configureAndroid()
                defaultConfig.targetSdk = 37
            }
        }
}
