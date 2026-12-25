pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "gita-focus"

include(":app")
include(":data")
include(":designsystem")
include(":domain")
include(":features")
include(":speech")
include(":watcher")
