plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

fun property(name: String) = providers.gradleProperty(name).get()

android {
    namespace = "app.fitness"
    compileSdk = Sdk.COMPILE
    defaultConfig {
        applicationId = property("app.id")
        minSdk = Sdk.MIN
        targetSdk = Sdk.TARGET
        versionCode = property("app.versionCode").toInt()
        versionName = property("app.versionName")
    }
    buildFeatures { compose = true }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:download"))
    implementation(project(":core:ui"))
    implementation(project(":feature:setup"))
    implementation(project(":feature:exercises"))
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.coroutines)
    implementation(libs.lifecycle.compose)
    implementation(libs.navigation)
}
