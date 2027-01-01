package app.fitness.feature.plan

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.PlannedExercise
import app.fitness.core.model.Workout
import app.fitness.core.model.WorkoutTemplate
import app.fitness.core.ui.text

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

/** Such as "3 × 8–12" or "20 min". */
@Composable
internal fun PlannedExercise.target() = (if (isCardio && sets == 1) "" else "$sets × ") + goal.text()

@Composable
internal fun WorkoutTemplate.facts() = listOfNotNull(
    pluralStringResource(R.plurals.days, workouts, workouts),
    stringResource(if (level == null) R.string.yours else if (home) R.string.home else R.string.gym),
    if (hasCardio) stringResource(R.string.with_cardio) else null,
).joinToString(" · ")
