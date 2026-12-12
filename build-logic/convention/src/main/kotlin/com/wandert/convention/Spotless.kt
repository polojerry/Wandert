package com.wandert.convention

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** ktlint formatting for the module's Kotlin sources and Gradle scripts. Rules live in `.editorconfig`. */
internal fun Project.configureSpotless() {
    pluginManager.apply("com.diffplug.spotless")
    val ktlintVersion = libs.findVersion("ktlint").get().requiredVersion
    // Passed explicitly: without it Spotless hands ktlint relative paths and the rules in the
    // root .editorconfig are silently ignored in favour of ktlint's defaults.
    val editorConfig = rootDir.resolve(".editorconfig")
    extensions.configure<SpotlessExtension> {
        kotlin {
            target("src/**/*.kt")
            targetExclude("**/generated/**")
            ktlint(ktlintVersion).setEditorConfigPath(editorConfig)
        }
        kotlinGradle {
            target("*.gradle.kts")
            ktlint(ktlintVersion).setEditorConfigPath(editorConfig)
        }
    }
}
