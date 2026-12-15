plugins {
    id("com.android.application") version "9.5.3"
}

android {
    namespace = "city.debug.demo"
    compileSdk = 36
    defaultConfig {
        applicationId = "city.debug.demo"
        minSdk = 26
        targetSdk = 36
        if (project.hasProperty("cityTest")) applicationIdSuffix = ".preview"
        versionCode = 4
        versionName = "0.4"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
