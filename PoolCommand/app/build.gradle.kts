plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.poolcommand.app"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.poolcommand.app"
        minSdk = 24
        targetSdk = 34
        // Goes up with every GitHub build, so phones can tell when a newer one is out.
        versionCode = 100 + (System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0)
        versionName = "2.2"
    }
    // The same key signs every build, so a new version installs over the old one and keeps its data.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
