plugins {
    id("fitness.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    buildFeatures { buildConfig = true }
    defaultConfig {
        for (name in listOf("packsUrl", "releasesUrl")) {
            val field = name.replace("Url", "_URL").uppercase()
            buildConfigField("String", field, "\"${providers.gradleProperty("app.$name").get()}\"")
        }
    }
}

dependencies {
    implementation(libs.core)
    implementation(libs.coroutines)
    implementation(libs.serialization)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.mockwebserver)
}
