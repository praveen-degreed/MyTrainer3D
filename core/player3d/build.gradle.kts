plugins { id("fitness.compose") }

dependencies {
    implementation(libs.lifecycle.compose)
    implementation(project(":core:download"))
    implementation(project(":core:model"))
    implementation(project(":core:ui"))
    implementation(project(":third_party:exercise-player"))
}
