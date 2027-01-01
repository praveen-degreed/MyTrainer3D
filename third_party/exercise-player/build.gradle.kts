plugins { id("fitness.compose") }

android { namespace = "app.talktofit.exerciseplayer" }

dependencies {
    api(libs.compose.ui)
    implementation(libs.annotation)
}
