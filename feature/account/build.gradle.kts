plugins { id("fitness.feature") }

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:download"))
    implementation(project(":core:google"))
    implementation(project(":core:player3d"))
    implementation(libs.activity.compose)
}
