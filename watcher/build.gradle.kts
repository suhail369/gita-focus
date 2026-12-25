plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "gita.pause.watcher"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }
}

dependencies {
    implementation(project(":domain"))

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}
