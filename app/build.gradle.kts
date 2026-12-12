plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dz.wassitanem.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "dz.wassitanem.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}

dependencies {
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
}
