plugins { id("fitness.compose") }

dependencies {
    implementation(libs.activity.compose)
    implementation(project(":core:model"))
    implementation(libs.coil)
}
