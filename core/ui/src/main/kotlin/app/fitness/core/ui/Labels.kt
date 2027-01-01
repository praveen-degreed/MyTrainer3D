package app.fitness.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.Body
import app.fitness.core.model.DayPart
import app.fitness.core.model.DoneSet
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.Goal
import app.fitness.core.model.PlannedExercise
import app.fitness.core.model.Workout
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// The app is in English only, whatever the phone uses.
private val Language = Locale.ENGLISH
private val ShortDate = DateTimeFormatter.ofPattern("d MMM", Language)
private val ShortTime = DateTimeFormatter.ofPattern("HH:mm", Language)
private val LongDate = DateTimeFormatter.ofPattern("EEEE d MMM", Language)

val DayOfWeek.fullName: String get() = getDisplayName(TextStyle.FULL, Language)
val DayOfWeek.shortName: String get() = getDisplayName(TextStyle.SHORT, Language)
val LocalDate.short: String get() = format(ShortDate)
val LocalDate.long: String get() = format(LongDate)
val LocalTime.short: String get() = format(ShortTime)

val Goal.range get() = if (min == max) "$min" else "$min–$max"

/** Such as "8–12", "30 s each side" or "20 min". */
@Composable
fun Goal.text(): String {
    val side = if (eachSide) " " + stringResource(R.string.each_side) else ""
    return range + unit.short + side
}

val Goal.Unit.short
    get() = when (this) {
        Goal.Unit.Reps -> ""
        Goal.Unit.Seconds -> " s"
        Goal.Unit.Minutes -> " min"
    }

/** Without ".0", such as "40" or "42.5". */
val Double.kg: String get() = if (this % 1.0 == 0.0) toLong().toString() else toString()

/** Such as "40 kg × 8", "8 reps" or "30 s". */
@Composable
fun DoneSet.text(unit: Goal.Unit): String {
    val kg = weight?.let { it.kg + " kg × " }
    return if (kg == null && unit == Goal.Unit.Reps) stringResource(R.string.reps_done, amount) else kg.orEmpty() + amount + unit.short
}

@Composable
fun Workout.title() = name.ifBlank { stringResource(if (isRest) R.string.rest else R.string.workout) }

/** Such as "15 sets + 20 min cardio · about 40 min". */
@Composable
fun Workout.amount(): String {
    val work = listOfNotNull(
        if (sets > 0) pluralStringResource(R.plurals.sets, sets, sets) else null,
        if (cardioMinutes > 0) stringResource(R.string.cardio_minutes, cardioMinutes) else null,
    ).joinToString(" + ")
    return "$work · " + stringResource(R.string.about_minutes, minutes)
}

/** Such as "3 × 8–12" or "20 min". */
@Composable
fun PlannedExercise.target() = (if (isCardio && sets == 1) "" else "$sets × ") + goal.text()

@Composable
fun FinishedWorkout.title() = name.ifBlank { stringResource(R.string.workout) }

/** Such as "Good morning, Asha". */
@Composable
fun DayPart.greeting(name: String): String {
    val text = stringResource(
        when (this) {
            DayPart.Morning -> R.string.good_morning
            DayPart.Afternoon -> R.string.good_afternoon
            DayPart.Evening -> R.string.good_evening
        },
    )
    return if (name.isEmpty()) text else "$text, $name"
}

/** When the last backup was made. [at] is in milliseconds. */
@Composable
fun lastSaved(at: Long): String {
    val time = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault())
    return stringResource(R.string.last_saved, time.toLocalDate().long, time.toLocalTime().short)
}

val Body.label
    @Composable get() = stringResource(if (this == Body.Male) R.string.body_male else R.string.body_female)
