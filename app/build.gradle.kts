plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}

android {
    namespace = "ru.watercolor.academy"
    compileSdk = 35

    defaultConfig {
        applicationId = "ru.watercolor.academy"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}
