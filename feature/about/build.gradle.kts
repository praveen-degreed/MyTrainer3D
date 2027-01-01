plugins { id("fitness.feature") }

dependencies {
    implementation(project(":core:data"))
    implementation(libs.activity.compose)
}

// The licence texts have to ship with the app.
android { sourceSets["main"].assets.srcDir("../../third_party/assets") }
