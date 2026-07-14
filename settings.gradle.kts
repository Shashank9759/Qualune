rootProject.name = "qualune"

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":core")
include(":android")
include(":ios")
include(":compose-dashboard")
include(":sample-android")
include(":benchmark")
