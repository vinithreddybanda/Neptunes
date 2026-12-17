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
        versionCode = 2
        versionName = "0.1.1"
    }

    buildFeatures {
        compose = true
    }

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

    // SF Symbol artwork, weights, rendering modes, and symbol-effect engine.
    implementation("com.github.cosmictaserdev-creator.Jetpack_SF_Symbols:sfsymbols:1.1.1")
}
