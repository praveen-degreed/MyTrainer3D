import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

object Sdk {
    const val COMPILE = 37
    const val MIN = 31
    const val TARGET = 36
}

internal fun Project.lib(name: String) = extensions.getByType<VersionCatalogsExtension>().named("libs").findLibrary(name).get()
