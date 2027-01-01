plugins { id("fitness.compose") }

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:ui"))
    implementation(project(":third_party:exercise-player"))
}
