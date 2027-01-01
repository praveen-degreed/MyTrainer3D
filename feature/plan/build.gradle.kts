plugins { id("fitness.feature") }

dependencies {
    implementation(project(":core:data"))
    implementation(libs.activity.compose)
}
