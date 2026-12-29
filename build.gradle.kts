pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories.setFrom(pluginManagement.repositories)

    // Versiones de AndroidX gestionadas centralmente
    val androidX = [
        "core-ktx": "1.13.0",
        "material": "1.11.0",
        "constraintlayout": "2.1.4",
        "lifecycle": "2.6.1",
        "room": "2.5.1",
        "nav": "2.7.6"
    ]

    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "pichincha-transferencias-jefe"
include ":app"