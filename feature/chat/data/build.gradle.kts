plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.wandert.feature.chat.data"
}

dependencies {
    api(projects.feature.chat.domain) // TextAgent is an AgentSource
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.ai)
}
