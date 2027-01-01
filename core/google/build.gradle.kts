plugins {
    id("fitness.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    buildFeatures { buildConfig = true }
    defaultConfig { buildConfigField("boolean", "LOGIN", providers.gradleProperty("app.googleLogin").get()) }
}

dependencies {
    implementation(project(":core:data"))
    implementation(libs.coroutines)
    implementation(libs.coroutines.play)
    implementation(libs.play.auth)
    implementation(libs.serialization)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.mockwebserver)
}
