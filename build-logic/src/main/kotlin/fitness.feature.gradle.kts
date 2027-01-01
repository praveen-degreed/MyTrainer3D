/** One screen area. Features use core modules and never each other. */
plugins { id("fitness.compose") }

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:ui"))
    implementation(lib("lifecycle-compose"))
    implementation(lib("lifecycle-viewmodel"))
}
