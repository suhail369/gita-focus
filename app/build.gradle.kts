import com.android.build.api.artifact.SingleArtifact

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "gita.pause.app"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        // Permanent once the app is published.
        applicationId = "com.suhail369.gita"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Milestone 1 only: this computer's debug key lets the release build be installed on test phones.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val verifyReleaseManifest = tasks.register<VerifyReleaseManifest>("verifyReleaseManifest") {
            mergedManifest = variant.artifacts.get(SingleArtifact.MERGED_MANIFEST)
            applicationId = variant.applicationId
            report = layout.buildDirectory.file("reports/release-permissions.txt")
        }
        tasks.named("check") { dependsOn(verifyReleaseManifest) }
    }
}

dependencies {
    implementation(project(":data"))
    implementation(project(":designsystem"))
    implementation(project(":domain"))
    implementation(project(":features"))
    implementation(project(":speech"))
    implementation(project(":watcher"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)

    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
}
