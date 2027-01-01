package app.fitness.feature.plan

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.Goal
import app.fitness.core.model.PlannedExercise
import app.fitness.core.model.Workout
import app.fitness.core.model.WorkoutTemplate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// The app is in English only, whatever the phone uses.
private val Language = Locale.ENGLISH
private val ShortDate = DateTimeFormatter.ofPattern("d MMM", Language)
private val LongDate = DateTimeFormatter.ofPattern("EEEE d MMM", Language)

internal val DayOfWeek.fullName: String get() = getDisplayName(TextStyle.FULL, Language)
internal val DayOfWeek.shortName: String get() = getDisplayName(TextStyle.SHORT, Language)
internal val LocalDate.short: String get() = format(ShortDate)
internal val LocalDate.long: String get() = format(LongDate)

@Composable
internal fun Workout.title() = name.ifBlank { stringResource(if (isRest) R.string.rest else R.string.workout) }

/** Such as "15 sets + 20 min cardio · about 40 min". */
@Composable
internal fun Workout.amount(): String {
    val work = listOfNotNull(
        if (sets > 0) pluralStringResource(R.plurals.sets, sets, sets) else null,
        if (cardioMinutes > 0) stringResource(R.string.cardio_minutes, cardioMinutes) else null,
    ).joinToString(" + ")
    return "$work · " + stringResource(R.string.about_minutes, minutes)
}

internal val Goal.range get() = if (min == max) "$min" else "$min–$max"

/** Such as "3 × 8–12" or "20 min". */
@Composable
internal fun PlannedExercise.target(): String {
    val unit = when (goal.unit) {
        Goal.Unit.Reps -> ""
        Goal.Unit.Seconds -> " s"
        Goal.Unit.Minutes -> " min"
    }
    val side = if (goal.eachSide) " " + stringResource(R.string.item_each_side).lowercase() else ""
    return (if (isCardio && sets == 1) "" else "$sets × ") + goal.range + unit + side
}

@Composable
internal fun WorkoutTemplate.facts() = listOfNotNull(
    pluralStringResource(R.plurals.days, workouts, workouts),
    stringResource(if (level == null) R.string.yours else if (home) R.string.home else R.string.gym),
    if (hasCardio) stringResource(R.string.with_cardio) else null,
).joinToString(" · ")
