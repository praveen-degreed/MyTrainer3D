plugins { id("fitness.library") }

dependencies {
    api(project(":core:model"))
    implementation(libs.coroutines)
    implementation(libs.datastore)
    implementation(libs.serialization)
}
