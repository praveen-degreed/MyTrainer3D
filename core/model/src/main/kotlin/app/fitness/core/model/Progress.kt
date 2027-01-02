package app.fitness.core.model

import java.time.DayOfWeek
import java.time.LocalDate

/** A week with this many workout days counts for the row of weeks, so rest days never break it. */
const val GOOD_WEEK = 3

/** The weekly minimum of moderate activity that the WHO advises for adults. */
const val WEEKLY_MINUTES = 150

fun History.trainedDays(): Set<LocalDate> = workouts.mapTo(mutableSetOf()) { it.date }

/** How many good weeks follow each other up to now. This week counts once it is good, and does not break the row before that. */
fun History.goodWeeksInARow(today: LocalDate): Int {
    val good = trainedDays().groupingBy { Week.of(it) }.eachCount().filterValues { it >= GOOD_WEEK }.keys
    val now = Week.of(today)
    val last = if (now in good) now else now + -1
    return generateSequence(last) { it + -1 }.takeWhile { it in good }.count()
}

/**
 * The sets of each muscle group in [week]. A muscle that only helps counts for its share of the set.
 * Cardio is not counted in sets.
 */
fun History.setsByGroup(week: Week, exercises: Map<String, Exercise>): Map<MuscleGroup, Double> {
    val sums = MuscleGroup.entries.filter { it != MuscleGroup.Cardio }.associateWithTo(linkedMapOf()) { 0.0 }
    for (done in workouts.filter { Week.of(it.date) == week }.flatMap { it.exercises }) {
        val exercise = exercises[done.exercise]?.takeIf { it.group != MuscleGroup.Cardio } ?: continue
        val shares = exercise.trainedMuscles.groupBy { MuscleGroup.of(it.name) }.mapValues { (_, muscles) -> muscles.maxOf { it.share } }
        for ((group, share) in shares) sums[group] = sums.getValue(group) + done.sets.size * share
    }
    return sums
}

fun History.cardioMinutes(date: LocalDate) = workouts.filter { it.date == date }.sumOf { it.cardioMinutes }

/** Cardio from the workouts and the minutes that were written down. */
fun activeMinutes(week: Week, history: History, diary: Diary) =
    DayOfWeek.entries.map(week::date).sumOf { history.cardioMinutes(it) + diary[it].minutes }

/** The best weight of each day with [exercise], oldest first. */
fun History.bestWeights(exercise: String): List<Point> = workouts
    .mapNotNull { workout -> workout.exercises.find { it.exercise == exercise }?.bestWeight?.let { Point(workout.date, it) } }
    .groupBy { it.date }.map { (_, points) -> points.maxBy { it.value } }

/** The exercises that were done with a weight, the most used first. */
fun History.liftsByUse(): List<String> = workouts.flatMap { it.exercises }.filter { it.bestWeight != null }
    .groupingBy { it.exercise }.eachCount().entries.sortedByDescending { it.value }.map { it.key }

/** The main muscle groups, without cardio. */
fun Workout.groups(all: Map<String, Exercise>) = groups(exercises.map { it.exercise }, all)
fun FinishedWorkout.groups(all: Map<String, Exercise>) = groups(exercises.map { it.exercise }, all)
/** Only what is done already. */
fun Session.groups(all: Map<String, Exercise>) = groups(exercises.filter { item -> item.sets.any { it.done } }.map { it.exercise }, all)

private fun groups(ids: List<String>, all: Map<String, Exercise>): Set<MuscleGroup> = ids.mapNotNull { all[it]?.group }.toSet() - MuscleGroup.Cardio

/** A muscle with at least this share of the work needs rest too. */
private const val HARD_WORK = 0.5f

/** The muscle groups that worked hard today or yesterday, also as helpers. */
fun History.tiredGroups(today: LocalDate, all: Map<String, Exercise>): Set<MuscleGroup> =
    workouts.filter { it.date == today || it.date == today.minusDays(1) }.flatMap { it.exercises }
        .mapNotNull { all[it.exercise] }.filter { it.group != MuscleGroup.Cardio }
        .flatMap { exercise -> exercise.muscles.filter { it.share >= HARD_WORK }.map { MuscleGroup.of(it.name) } }.toSet()
