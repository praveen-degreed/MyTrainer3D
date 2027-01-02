package app.fitness.feature.workout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.DoneSet
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.History
import app.fitness.core.model.MuscleGroup
import app.fitness.core.model.groups
import app.fitness.core.model.next
import app.fitness.core.ui.BodyPicture
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.LinkButton
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.long
import app.fitness.core.ui.text
import app.fitness.core.ui.title
import java.util.Locale
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Why a finished workout is on screen: to look at it, or because it was done or written down just now. */
enum class Look { Later, Done, Added }

/** One finished workout. */
@Composable
fun FinishedRoute(
    startedAt: Long, look: Look, workouts: WorkoutRepository, exercises: ExerciseRepository, preferences: Preferences, onExercise: (String) -> Unit, onClose: () -> Unit,
) {
    val history by workouts.history.collectAsStateWithLifecycle(null)
    val profile by preferences.profile.collectAsStateWithLifecycle(null)
    val all by produceState<Map<String, Exercise>?>(null) { value = exercises.exercises().associateBy { it.id } }
    val scope = rememberCoroutineScope()
    var editing by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        val known = all ?: return@Column
        val workout = history?.get(startedAt) ?: return@Column
        val name = profile?.name ?: return@Column
        val edit = { editing = true }
        if (editing) EditScreen(workout, known, { change -> scope.launch { workouts.changeFinished(startedAt, change) } }) { editing = false }
        else when (look) {
            Look.Done -> DoneScreen(workout, known, name, onClose)
            Look.Added -> AddedScreen(workout, known, edit, onClose)
            Look.Later -> DetailScreen(workout, history!!, known, onExercise, edit, { scope.launch { workouts.delete(startedAt); onClose() } }, onClose)
        }
    }
}

@Composable
private fun DoneScreen(workout: FinishedWorkout, all: Map<String, Exercise>, name: String, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    Result(workout.groups(all), { MainButton(stringResource(UiR.string.done), onClose, Modifier.fillMaxWidth().heightIn(min = 60.dp)) }) {
        val title = if (name.isEmpty()) stringResource(R.string.well_done) else stringResource(R.string.well_done_name, name)
        Text(title, Modifier.semantics { heading() }, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge)
        val (sets, exercises) = workout.exercises.sumOf { it.sets.size } to workout.exercises.size
        Text(pluralStringResource(UiR.plurals.sets, sets, sets) + " · " + pluralStringResource(UiR.plurals.exercises, exercises, exercises), color = MaterialTheme.colorScheme.onSurfaceVariant)
        val next = workout.exercises.mapNotNull { done -> done.next()?.let { done to it } }
        if (next.isEmpty()) return@Result
        Text(stringResource(R.string.next_time), Modifier.fillMaxWidth().padding(top = 16.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        for ((done, time) in next) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                Text(all[done.exercise]?.name ?: done.exercise, Modifier.weight(1f))
                if (time.advice.isMore) Icon(painterResource(R.drawable.ic_arrow_up), null, tint = MaterialTheme.colorScheme.primary)
                // The heaviest set says it all.
                val set = time.sets.maxBy { it.weight ?: it.amount.toDouble() }
                Text(DoneSet(set.weight, set.amount).text(done.unit), style = MaterialTheme.typography.titleMedium)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun AddedScreen(workout: FinishedWorkout, all: Map<String, Exercise>, onEdit: () -> Unit, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    Result(workout.groups(all), {
        MainButton(stringResource(UiR.string.done), onClose, Modifier.fillMaxWidth().heightIn(min = 60.dp))
        LinkButton(stringResource(R.string.change_weights), onEdit, Modifier.fillMaxWidth())
    }) {
        Text(stringResource(R.string.past_added), Modifier.semantics { heading() }, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge)
        Text("${workout.title()} · ${workout.date.long}", textAlign = TextAlign.Center)
        Text(stringResource(R.string.past_added_text), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** After the last set of a free workout. */
@Composable
internal fun OneMoreScreen(trained: Set<MuscleGroup>, onPick: () -> Unit, onFinish: () -> Unit) = Column(Modifier.statusBarsPadding()) {
    Result(trained, {
        MainButton(stringResource(R.string.pick_another), onPick, Modifier.fillMaxWidth().heightIn(min = 60.dp))
        QuietButton(stringResource(R.string.finish_workout), onFinish, Modifier.fillMaxWidth())
    }) { Text(stringResource(R.string.one_more), Modifier.semantics { heading() }, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge) }
}

/** The muscles that worked, a few words, and what to do now at the bottom. */
@Composable
private fun Result(trained: Set<MuscleGroup>, buttons: @Composable ColumnScope.() -> Unit, content: @Composable ColumnScope.() -> Unit) = Column(Modifier.fillMaxSize().navigationBarsPadding()) {
    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(4.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        BodyPicture(trained, 230.dp, Modifier.padding(bottom = 12.dp))
        content()
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), Arrangement.spacedBy(8.dp), content = buttons)
}

@Composable
private fun DetailScreen(
    workout: FinishedWorkout, history: History, all: Map<String, Exercise>,
    onExercise: (String) -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, onClose: () -> Unit,
) {
    var deleting by rememberSaveable { mutableStateOf(false) }
    val nameOf = { id: String -> all[id]?.name ?: id }
    TitleBar(workout.date.long, onClose)
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp).navigationBarsPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(workout.title(), Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            BodyPicture(workout.groups(all), 100.dp)
        }
        val best = history.newBests(workout).joinToString { nameOf(it.exercise) }
        if (best.isNotEmpty()) Text(stringResource(R.string.new_best, best), Modifier.padding(top = 6.dp), MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        Column(Modifier.padding(vertical = 16.dp)) {
            if (workout.sets > 0) Fact(R.string.sum_sets, "${workout.sets}")
            if (workout.lifted > 0) Fact(R.string.sum_lifted, stringResource(R.string.sum_lifted_kg, String.format(Locale.ENGLISH, "%,.0f", workout.lifted)))
            Fact(R.string.sum_time, workout.time())
            if (workout.cardioMinutes > 0) Fact(R.string.sum_cardio, stringResource(R.string.min, workout.cardioMinutes))
        }
        for (item in workout.exercises) {
            val sets = item.sets.map { it.text(item.unit) }.joinToString(", ")
            ExerciseRow(item.exercise, nameOf(item.exercise), sets, { onExercise(item.exercise) })
        }
        QuietButton(stringResource(R.string.change_weights), onEdit, Modifier.fillMaxWidth().padding(top = 20.dp))
        QuietButton(stringResource(R.string.delete_workout), { deleting = true }, Modifier.fillMaxWidth().padding(top = 8.dp))
    }
    if (deleting) Sheet(stringResource(R.string.delete_title), stringResource(R.string.delete_text), { deleting = false }) {
        MainButton(stringResource(UiR.string.delete), onDelete, Modifier.fillMaxWidth())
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
