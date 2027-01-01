package app.fitness.feature.plan

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.WorkoutTemplate

@Composable
internal fun WorkoutTemplate.facts() = listOfNotNull(
    pluralStringResource(R.plurals.days, workouts, workouts),
    stringResource(if (level == null) R.string.yours else if (home) R.string.home else R.string.gym),
    if (hasCardio) stringResource(R.string.with_cardio) else null,
).joinToString(" · ")
