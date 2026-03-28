pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "Lumora"

include(":app")
include(":core")
include(":iot")
include(":data")
include(":domain")
include(":feature:device-list")
include(":feature:device-control")
include(":feature:device-add")
include(":feature:automation")
include(":feature:user")
