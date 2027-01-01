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
rootProject.name = "MyTrainer3D"
include(":app")
include(":core:model", ":core:data", ":core:ui", ":core:player3d", ":core:download", ":core:google")
include(":feature:account", ":feature:setup", ":feature:exercises", ":feature:about", ":feature:plan", ":feature:update", ":feature:workout", ":feature:today", ":feature:diet", ":feature:progress")
include(":third_party:exercise-player")
