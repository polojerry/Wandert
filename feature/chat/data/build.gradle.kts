plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.wandert.feature.chat.data"
}

dependencies {
    api(projects.feature.chat.domain) // A2uiAgent is an AgentSource
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.ai)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
