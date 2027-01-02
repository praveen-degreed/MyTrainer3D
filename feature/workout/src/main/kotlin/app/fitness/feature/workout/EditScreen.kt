package app.fitness.feature.workout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.hasWeight
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.NumberField
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.kg

/** Corrects the sets of a finished workout. Every change is saved at once. */
@Composable
internal fun ColumnScope.EditScreen(workout: FinishedWorkout, all: Map<String, Exercise>, onChange: ((FinishedWorkout) -> FinishedWorkout) -> Unit, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    TitleBar(stringResource(R.string.change_weights), onClose)
    Column(Modifier.fillMaxWidth().weight(1f).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), Arrangement.spacedBy(6.dp)) {
        workout.exercises.forEachIndexed { i, done ->
            val exercise = all[done.exercise]
            Text(exercise?.name ?: done.exercise, Modifier.padding(top = 14.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            done.sets.forEachIndexed { j, set ->
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    Text(stringResource(R.string.set_number, j + 1), Modifier.weight(0.8f))
                    if (exercise?.hasWeight != false) {
                        NumberField(set.weight, stringResource(R.string.set_kg, j + 1), true, Modifier.weight(1f)) { kg -> onChange { it.change(i, j) { old -> old.copy(weight = kg) } } }
                        Text(stringResource(UiR.string.kg))
                    }
                    val unit = done.unit.word()
                    NumberField(set.amount.toDouble(), stringResource(R.string.set_amount, j + 1, unit), false, Modifier.weight(1f)) { amount ->
                        // An empty field is the moment before a new number.
                        if (amount != null) onChange { it.change(i, j) { old -> old.copy(amount = amount.toInt()) } }
                    }
                    Text(unit)
                }
            }
        }
    }
    MainButton(stringResource(UiR.string.done), onClose, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).navigationBarsPadding())
}
