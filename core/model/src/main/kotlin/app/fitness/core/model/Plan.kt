package app.fitness.core.model

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate

/** A ready-made week, Monday first. [level] is null for the user's own. */
@Serializable
data class WorkoutTemplate(
    val id: String, val name: String, val days: List<Workout>,
    val level: Level? = null, val home: Boolean = false, val suits: String = "",
) {
    val workouts get() = days.count { !it.isRest }
    val hasCardio get() = days.any { it.cardioMinutes > 0 }
}

/** Everything the user planned. It is what is stored on the phone. */
@Serializable
data class Plan(val schedule: WeekSchedule<Workout> = WeekSchedule(), val templates: List<WorkoutTemplate> = emptyList()) {
    fun workout(week: Week, day: DayOfWeek): Workout = schedule[week, day] ?: Workout()
    fun week(week: Week): List<Workout> = DayOfWeek.entries.map { workout(week, it) }

    fun workout(date: LocalDate) = workout(Week.of(date), date.dayOfWeek)

    /** The first training day after [date], within two weeks. */
    fun nextAfter(date: LocalDate): Pair<LocalDate, Workout>? =
        (1L..14L).map(date::plusDays).map { it to workout(it) }.find { !it.second.isRest }

    /** Each workout of [week] and of the user's own templates, once. */
    fun workouts(week: Week): List<Workout> = (week(week) + templates.flatMap { it.days }).filter { !it.isRest }.distinct()

    fun edit(week: Week, changes: Map<DayOfWeek, Workout>, scope: EditScope) = copy(schedule = schedule.edit(week, changes, scope))

    fun use(template: WorkoutTemplate, start: LocalDate) =
        copy(schedule = schedule.replaceFrom(start, DayOfWeek.entries.zip(template.days).toMap()))

    fun saveTemplate(name: String, week: Week): Plan {
        val number = (templates.maxOfOrNull { it.id.removePrefix(OWN).toInt() } ?: 0) + 1
        return copy(templates = templates + WorkoutTemplate("$OWN$number", name, week(week)))
    }

    fun deleteTemplate(id: String) = copy(templates = templates.filter { it.id != id })
}

private const val OWN = "own-"

/** What changes when [workout] of one day moves to [to]: the two days swap. */
fun List<Workout>.moving(workout: Workout, from: DayOfWeek, to: DayOfWeek) = mapOf(to to workout, from to this[to.ordinal])

/** What changes when [workout] of one day is copied to [to]. */
fun copying(workout: Workout, from: DayOfWeek, to: DayOfWeek) = mapOf(from to workout, to to workout)
