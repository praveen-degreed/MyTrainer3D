package app.fitness.core.model

/** What the user told about themselves. [name] is empty when they gave none. [body] is the one that the 3D shows. */
data class Profile(val name: String = "", val body: Body = Body.Male) {
    companion object {
        const val MAX_NAME = 30
    }
}
