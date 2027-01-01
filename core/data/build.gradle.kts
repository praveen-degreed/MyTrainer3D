plugins {
    id("fitness.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    api(project(":core:model"))
    implementation(libs.coroutines)
    implementation(libs.datastore)
    implementation(libs.serialization)
}
