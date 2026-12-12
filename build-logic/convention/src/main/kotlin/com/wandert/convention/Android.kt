package com.wandert.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion

/** SDK levels, Java version and test runner shared by the app and every Android library. */
internal fun CommonExtension.configureAndroid() {
    // The a2ui test artifacts need the minor API level.
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig.minSdk = 28
    defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    compileOptions.sourceCompatibility = JavaVersion.VERSION_11
    compileOptions.targetCompatibility = JavaVersion.VERSION_11
}
