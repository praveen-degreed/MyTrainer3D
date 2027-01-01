pluginManagement {
    includeBuild("build-logic")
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
rootProject.name = "exercise-app"
include(":app")
include(":core:model", ":core:data", ":core:ui", ":core:player3d", ":core:download")
include(":feature:setup", ":feature:exercises")
include(":third_party:exercise-player")
