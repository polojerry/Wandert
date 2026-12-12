package com.wandert.convention

import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** detekt with compose-rules. Overrides of detekt's defaults live in `config/detekt/detekt.yml`. */
internal fun Project.configureDetekt() {
    pluginManager.apply("io.gitlab.arturbosch.detekt")
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootDir.resolve("config/detekt/detekt.yml"))
        source.setFrom(files("src"))
        parallel = true
    }
    dependencies {
        "detektPlugins"(libs.findLibrary("compose-rules-detekt").get())
    }
}
