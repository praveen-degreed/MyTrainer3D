plugins { id("fitness.feature") }

dependencies {
    implementation(project(":core:download"))
    implementation(libs.activity.compose)
}
