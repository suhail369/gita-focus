plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "gita.pause.speech"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.mlkit.speech)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}
