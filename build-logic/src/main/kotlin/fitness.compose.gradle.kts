/** A library module that draws something. */
plugins {
    id("fitness.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android { buildFeatures { compose = true } }

dependencies {
    implementation(platform(lib("compose-bom")))
    implementation(lib("compose-material3"))
}
