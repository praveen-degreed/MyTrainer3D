plugins { id("fitness.feature") }

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:download"))
    implementation(project(":core:player3d"))
    implementation(libs.activity.compose)
    implementation(libs.core)
}
