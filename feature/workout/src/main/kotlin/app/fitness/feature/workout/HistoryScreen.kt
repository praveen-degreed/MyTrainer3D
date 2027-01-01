package app.fitness.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.History
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.long
import app.fitness.core.ui.text
import java.util.Locale
import kotlinx.coroutines.launch
import app.fitness.core.ui.R as UiR

@Composable
fun HistoryRoute(workouts: WorkoutRepository, onWorkout: (Long) -> Unit, onBack: () -> Unit) {
    val history by workouts.history.collectAsStateWithLifecycle(null)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        TitleBar(stringResource(R.string.history), onBack)
        val done = history?.workouts?.asReversed() ?: return@Column
        if (done.isEmpty()) Text(stringResource(R.string.history_empty), Modifier.padding(20.dp))
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding(), contentPadding = PaddingValues(20.dp, 8.dp)) {
            items(done, { it.startedAt }) { ExerciseRow(it.exercises.first().exercise, it.title(), "${it.date.long} · ${it.amount()}", { onWorkout(it.startedAt) }) }
        }
    }
}

/** One finished workout. [justDone] greets the user after the last set. */
@Composable
fun FinishedRoute(startedAt: Long, justDone: Boolean, workouts: WorkoutRepository, exercises: ExerciseRepository, onExercise: (String) -> Unit, onClose: () -> Unit) {
    val history by workouts.history.collectAsStateWithLifecycle(null)
    val names by produceState(emptyMap<String, Exercise>()) { value = exercises.exercises().associateBy { it.id } }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        val all = history ?: return@Column
        val workout = all[startedAt] ?: return@Column
        FinishedScreen(workout, all, justDone, { names[it]?.name ?: it }, onExercise, { scope.launch { workouts.delete(startedAt); onClose() } }, onClose)
    }
}

@Composable
private fun FinishedScreen(
    workout: FinishedWorkout, history: History, justDone: Boolean, nameOf: (String) -> String,
    onExercise: (String) -> Unit, onDelete: () -> Unit, onClose: () -> Unit,
) {
    var deleting by rememberSaveable { mutableStateOf(false) }
    if (!justDone) TitleBar(workout.date.long, onClose)
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp).navigationBarsPadding()) {
        val title = workout.title()
        Text(if (justDone) stringResource(R.string.done_title, title) else title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        val best = history.newBests(workout).joinToString { nameOf(it.exercise) }
        if (best.isNotEmpty()) Text(stringResource(R.string.new_best, best), Modifier.padding(top = 6.dp), MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        if (justDone) Text(stringResource(R.string.done_saved), Modifier.padding(top = 6.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.padding(vertical = 16.dp)) {
            if (workout.sets > 0) Fact(R.string.sum_sets, "${workout.sets}")
            if (workout.lifted > 0) Fact(R.string.sum_lifted, stringResource(R.string.sum_lifted_kg, String.format(Locale.ENGLISH, "%,.0f", workout.lifted)))
            Fact(R.string.sum_time, workout.time())
            if (workout.cardioMinutes > 0) Fact(R.string.sum_cardio, stringResource(R.string.min, workout.cardioMinutes))
        }
        if (justDone) MainButton(stringResource(UiR.string.done), onClose, Modifier.fillMaxWidth().padding(bottom = 16.dp))
        for (item in workout.exercises) {
            val sets = item.sets.map { it.text(item.unit) }.joinToString(", ")
            ExerciseRow(item.exercise, nameOf(item.exercise), sets, { onExercise(item.exercise) })
        }
        if (!justDone) QuietButton(stringResource(R.string.delete_workout), { deleting = true }, Modifier.fillMaxWidth().padding(top = 20.dp))
    }
    if (deleting) Sheet(stringResource(R.string.delete_title), stringResource(R.string.delete_text), { deleting = false }) {
        MainButton(stringResource(R.string.delete), onDelete, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.keep), { deleting = false }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Fact(label: Int, value: String) = Column {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(stringResource(label))
        Text(value, style = MaterialTheme.typography.headlineMedium)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun FinishedWorkout.title() = name.ifBlank { stringResource(R.string.workout) }

@Composable
private fun FinishedWorkout.time() = stringResource(R.string.min, ((seconds + 30) / 60).coerceAtLeast(1).toInt())

@Composable
private fun FinishedWorkout.amount() = listOfNotNull(
    if (sets > 0) pluralStringResource(R.plurals.sets, sets, sets) else null, time(),
).joinToString(" · ")
