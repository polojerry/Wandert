plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.compose)
}

android {
    namespace = "com.wandert.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)

    testImplementation(libs.junit)
}
