plugins {
    `kotlin-dsl`
}

group = "com.wandert.buildlogic"

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.detekt.gradle.plugin)
    compileOnly(libs.spotless.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "com.wandert.convention.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "com.wandert.convention.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidLint") {
            id = "com.wandert.convention.android.lint"
            implementationClass = "AndroidLintConventionPlugin"
        }
        register("compose") {
            id = "com.wandert.convention.compose"
            implementationClass = "ComposeConventionPlugin"
        }
        register("jvmLibrary") {
            id = "com.wandert.convention.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
    }
}
