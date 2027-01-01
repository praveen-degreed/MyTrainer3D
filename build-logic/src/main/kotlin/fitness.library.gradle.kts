/** Every Android library module. The namespace follows from the path: `:core:data` is `app.fitness.core.data`. */
plugins { id("com.android.library") }

android {
    namespace = "app.fitness" + path.replace(':', '.').replace("-", "")
    compileSdk = Sdk.COMPILE
    defaultConfig { minSdk = Sdk.MIN }
    lint { warningsAsErrors = false; abortOnError = true }
}

dependencies { testImplementation(lib("junit")) }
