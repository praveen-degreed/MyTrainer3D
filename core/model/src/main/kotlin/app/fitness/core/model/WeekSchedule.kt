package app.fitness.core.model

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate

/** A week from Monday to Sunday. */
@JvmInline
@Serializable
value class Week(val number: Int) : Comparable<Week> {
    fun date(day: DayOfWeek): LocalDate = LocalDate.ofEpochDay(number * 7L - 3 + day.ordinal)
    operator fun plus(weeks: Int) = Week(number + weeks)
    override fun compareTo(other: Week) = number.compareTo(other.number)

    companion object {
        fun of(date: LocalDate) = Week(Math.floorDiv(date.toEpochDay() + 3, 7L).toInt())
    }
}

enum class EditScope { OnlyThisWeek, AllFutureWeeks }

/**
 * Something planned for each day of the week, such as workouts or meals.
 * [repeating] holds what a day is from a week on. [single] holds changes to one week. So an edit never changes an earlier week.
 */
@Serializable
data class WeekSchedule<T>(
    private val repeating: Map<DayOfWeek, Map<Week, T>> = emptyMap(),
    private val single: Map<DayOfWeek, Map<Week, T>> = emptyMap(),
) {
    val isEmpty get() = repeating.isEmpty() && single.isEmpty()

    /** Null when nothing was planned yet. */
    operator fun get(week: Week, day: DayOfWeek): T? {
        single[day]?.get(week)?.let { return it }
        return repeating[day]?.filterKeys { it <= week }?.maxByOrNull { it.key }?.value
    }

    /** True when this day was changed for this week only. */
    fun isChanged(week: Week, day: DayOfWeek) = single[day]?.containsKey(week) == true

    fun edit(week: Week, changes: Map<DayOfWeek, T>, scope: EditScope): WeekSchedule<T> =
        changes.entries.fold(this) { schedule, (day, value) -> schedule.edit(week, day, value, scope) }

    /** A new week plan. Days of this week before [start] stay as they were and change a week later. */
    fun replaceFrom(start: LocalDate, days: Map<DayOfWeek, T>): WeekSchedule<T> {
        val week = Week.of(start)
        return days.entries.fold(this) { schedule, (day, value) ->
            schedule.edit(if (day < start.dayOfWeek) week + 1 else week, day, value, EditScope.AllFutureWeeks)
        }
    }

    private fun edit(week: Week, day: DayOfWeek, value: T, scope: EditScope): WeekSchedule<T> {
        val changed = single[day].orEmpty()
        return when (scope) {
            EditScope.OnlyThisWeek -> copy(single = single + (day to changed + (week to value)))
            EditScope.AllFutureWeeks -> copy(
                repeating = repeating + (day to repeating[day].orEmpty().filterKeys { it < week } + (week to value)),
                single = single + (day to changed.filterKeys { it < week }),
            )
        }
    }
}
