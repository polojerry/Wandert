plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.convention.compose)
    alias(libs.plugins.google.services) apply false
}

// The file is each developer's own. Without it the app still builds, and every reply is "Agent unavailable".
if (file("google-services.json").exists()) {
    apply(
        plugin = libs.plugins.google.services
            .get()
            .pluginId,
    )
}

android {
    namespace = "com.wandert"
    defaultConfig {
        applicationId = "com.wandert"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(projects.core.a2ui)
    implementation(projects.core.designsystem)
    implementation(projects.feature.chat.data)
    implementation(projects.feature.chat.presentation)

    debugImplementation(platform(libs.firebase.bom))
    debugImplementation(libs.firebase.appcheck.debug)
}
