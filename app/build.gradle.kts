plugins {
    alias(libs.plugins.convention.android.application)
    alias(libs.plugins.convention.compose)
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
    implementation(projects.core.designsystem)
    implementation(projects.feature.chat.presentation)
}
