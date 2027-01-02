package app.fitness.core.model

import kotlinx.serialization.Serializable
import java.time.LocalDate

/** What the user wrote down for one day. [weight] is in kg, [minutes] are active minutes outside the workouts, [water] is in glasses, [sleep] in hours, and [eaten] are the meals that were ticked. */
@Serializable
data class DayLog(
    val weight: Double? = null, val minutes: Int = 0, val note: String = "", val water: Int = 0, val sleep: Double = 0.0,
    val eaten: Set<MealSlot> = emptySet(),
) {
    fun toggle(meal: MealSlot) = copy(eaten = if (meal in eaten) eaten - meal else eaten + meal)
}

/** Trackers that are only shown when the user wants them. Water is always shown now, but older backups still name it. */
enum class Tracker { Water, Sleep }

/** A value on a day, such as a weight. */
data class Point(val date: LocalDate, val value: Double)

/** The day logs, by epoch day. */
@Serializable
data class Diary(private val days: Map<Long, DayLog> = emptyMap()) {
    /** On how many days something was written. */
    val size get() = days.size

    operator fun get(date: LocalDate) = days[date.toEpochDay()] ?: DayLog()

    fun change(date: LocalDate, change: (DayLog) -> DayLog): Diary {
        val log = change(get(date))
        return Diary(if (log == DayLog()) days - date.toEpochDay() else days + (date.toEpochDay() to log))
    }

    /** Oldest first. */
    val weights: List<Point>
        get() = days.toSortedMap().mapNotNull { (day, log) -> log.weight?.let { Point(LocalDate.ofEpochDay(day), it) } }

    fun lastWeightBefore(date: LocalDate) = weights.lastOrNull { it.date < date }
}
