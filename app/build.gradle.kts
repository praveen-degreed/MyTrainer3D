import javax.inject.Inject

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
    flavorDimensions += "files"
    productFlavors {
        // Everything inside. Needs no internet.
        create("full") { isDefault = true }
        // Downloads the 3D files once.
        create("small")
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}

/** Unpacks the 3D packs, so the app can read them straight from its own file and nothing is stored twice. */
abstract class UnpackPacks @Inject constructor(private val files: FileSystemOperations, private val archives: ArchiveOperations) : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val packs: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun unpack() {
        files.sync {
            for (pack in packs) from(archives.zipTree(pack)) { into("3d") }
            into(output)
        }
    }
}

val packNames = Regex("\"file\": \"([^\"]+)\"").findAll(rootProject.file("core/download/src/main/assets/packs.json").readText()).map { it.groupValues[1] }.toList()
val unpackPacks = tasks.register<UnpackPacks>("unpackPacks") { packs.from(packNames.map { rootProject.file("3d/$it") }) }

androidComponents {
    onVariants(selector().withFlavor("files" to "full")) { it.sources.assets?.addGeneratedSourceDirectory(unpackPacks, UnpackPacks::output) }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:download"))
    implementation(project(":core:ui"))
    implementation(project(":feature:about"))
    implementation(project(":feature:plan"))
    implementation(project(":feature:setup"))
    implementation(project(":feature:update"))
    implementation(project(":feature:workout"))
    implementation(project(":feature:exercises"))
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.coroutines)
    implementation(libs.lifecycle.compose)
    implementation(libs.navigation)
}
