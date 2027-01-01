plugins {
    id("fitness.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    buildFeatures { buildConfig = true }
    defaultConfig { buildConfigField("String", "PACKS_URL", "\"${providers.gradleProperty("app.packsUrl").get()}\"") }
}

dependencies {
    implementation(libs.coroutines)
    implementation(libs.serialization)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.mockwebserver)
}
