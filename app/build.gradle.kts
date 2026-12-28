plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "id.muse.multiaccount"
    compileSdk = 35
    defaultConfig {
        // Separate package so v9 can be installed alongside the existing v8
        // without uninstalling it or overwriting its app data.
        applicationId = "id.muse.multiaccount.v9"
        minSdk = 23
        targetSdk = 35
        versionCode = 9
        versionName = "1.9.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.webkit:webkit:1.12.1")
}
