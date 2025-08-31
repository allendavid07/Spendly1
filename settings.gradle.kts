pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal() // This line tells Gradle where to find plugins
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Spendly3" // Make sure this matches your project name
include(":app")