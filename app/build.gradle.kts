plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.vinithreddybanda.neptune"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.vinithreddybanda.neptune"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "0.2.0"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.core:core-ktx:1.17.0")

    implementation(project(":core:innertube"))
    implementation(project(":core:lyrics"))
    implementation(project(":core:dedup"))
    implementation(project(":core:data"))
    implementation(project(":core:player"))
    implementation(project(":core:ui"))
    implementation(project(":core:sponsorblock"))

    // SF Symbol artwork, weights, rendering modes, and symbol-effect engine.
    implementation("com.github.cosmictaserdev-creator.Jetpack_SF_Symbols:sfsymbols:1.1.1")
}
