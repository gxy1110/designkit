pluginManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://repo1.maven.org/maven2")
        gradlePluginPortal()
        maven("https://plugins.gradle.org/m2")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "DesignKit"
include(":app")
include(":core")
include(":components")
include(":catalog")
