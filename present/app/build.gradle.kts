plugins {
    id("com.android.application") version "9.4.1"
}

android {
    namespace = "com.example.adaptive_ui_example"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.adaptive_ui_example"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
}
