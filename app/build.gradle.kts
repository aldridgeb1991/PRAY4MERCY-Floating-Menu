plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.pray4mercy.companion"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.pray4mercy.companion"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
