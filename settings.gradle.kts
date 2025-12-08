// File: C:/Users/USER/AndroidStudioProjects/mynotesapp/settings.gradle.kts

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal() // The official portal for Gradle plugins
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "My Notes App"
include(":app") // This line tells Gradle that the 'app' folder is a module.

