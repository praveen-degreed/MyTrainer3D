package app.fitness.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.long
import app.fitness.core.ui.title
import kotlinx.coroutines.flow.first

@Composable
fun HistoryRoute(workouts: WorkoutRepository, onWorkout: (Long) -> Unit, onBack: () -> Unit) {
    val history by workouts.history.collectAsStateWithLifecycle(null)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        TitleBar(stringResource(UiR.string.past_workouts), onBack)
        val done = history?.workouts?.asReversed() ?: return@Column
        if (done.isEmpty()) Text(stringResource(R.string.history_empty), Modifier.padding(20.dp))
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding(), contentPadding = PaddingValues(20.dp, 8.dp)) {
            items(done, { it.startedAt }) { ExerciseRow(it.exercises.first().exercise, it.title(), "${it.date.long} · ${it.amount()}", { onWorkout(it.startedAt) }) }
        }
    }
}

@Composable
internal fun FinishedWorkout.time() = stringResource(R.string.min, ((seconds + 30) / 60).coerceAtLeast(1).toInt())

@Composable
private fun FinishedWorkout.amount() = listOfNotNull(
    if (sets > 0) pluralStringResource(UiR.plurals.sets, sets, sets) else null, time(),
).joinToString(" · ")
