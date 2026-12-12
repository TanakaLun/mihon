plugins {
    alias(mihonx.plugins.android.library)
    alias(mihonx.plugins.compose)
    alias(mihonx.plugins.spotless)

    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "mihon.core.navigation"
}

dependencies {
    implementation(projects.presentationCore)
    api(libs.miuix.nav)

    api(libs.composeMaterialMotion)
    api(libs.androidx.compose.ui)
}
