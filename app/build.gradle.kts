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
        // For Google Play. Everything inside, and Play does the updates.
        create("play")
    }
    // What only the two versions from GitHub have: the app updates itself.
    for (name in listOf("full", "small")) sourceSets[name].kotlin.srcDir("src/github/kotlin")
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
    for (name in listOf("full", "play")) onVariants(selector().withFlavor("files" to name)) { it.sources.assets?.addGeneratedSourceDirectory(unpackPacks, UnpackPacks::output) }
}

/** All modules share one list of texts in the app. Of two with the same name Android keeps only one, without a warning. */
abstract class CheckTextNames : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val texts: ConfigurableFileCollection

    @TaskAction
    fun check() {
        val name = Regex("<(?:string|plurals) name=\"([^\"]+)\"")
        val twice = texts.flatMap { file -> name.findAll(file.readText()).map { it.groupValues[1] } }.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        if (twice.isNotEmpty()) throw GradleException("These texts are in more than one strings.xml. Rename them, or move them to :core:ui: $twice")
    }
}

val checkTextNames = tasks.register<CheckTextNames>("checkTextNames") {
    texts.from(rootProject.fileTree(rootDir) { include("app/src/*/res/values/strings.xml", "core/*/src/main/res/values/strings.xml", "feature/*/src/main/res/values/strings.xml") })
}
tasks.named("preBuild") { dependsOn(checkTextNames) }

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:download"))
    implementation(project(":core:google"))
    implementation(project(":core:ui"))
    implementation(project(":feature:about"))
    implementation(project(":feature:account"))
    implementation(project(":feature:plan"))
    implementation(project(":feature:progress"))
    implementation(project(":feature:setup"))
    implementation(project(":feature:today"))
    for (name in listOf("full", "small")) "${name}Implementation"(project(":feature:update"))
    implementation(project(":feature:workout"))
    implementation(project(":feature:diet"))
    implementation(project(":feature:exercises"))
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.coroutines)
    implementation(libs.lifecycle.compose)
    implementation(libs.navigation)
}
