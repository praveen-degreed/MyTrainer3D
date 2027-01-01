package app.fitness.core.model

import kotlinx.serialization.Serializable

/**
 * Everything the user has in the app, as one file. The workout that is going on is not part of it.
 * [app] and [version] have no default, so that another file is not taken for a backup. [day] is an epoch day.
 */
@Serializable
data class Backup(
    val app: String, val version: Int, val day: Long,
    val plan: Plan = Plan(), val meals: MealPlan = MealPlan(), val diary: Diary = Diary(), val history: History = History(),
    val savedExercises: Set<String> = emptySet(), val body: Body = Body.Male, val trackers: Set<Tracker> = emptySet(),
    val name: String = "",
) {
    /** Nothing that the user made. Small choices do not count. */
    val isEmpty get() = plan == Plan() && meals == MealPlan() && diary == Diary() && history == History()

    companion object {
        const val APP = "MyTrainer3D"

        /** Raise it when an older app could not read a new backup correctly. */
        const val VERSION = 1
    }
}
