package app.fitness.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.fitness.core.model.Difficulty
import app.fitness.core.model.Exercise

/** Search, filters and a list of exercises to choose from. A tap on a name opens it in 3D, and [choose] is the button at the end of its row. */
@Composable
fun <F> ExercisePicker(
    title: String, query: String, filters: List<F>, filter: F, choices: List<Exercise>, label: @Composable (F) -> String,
    onQuery: (String) -> Unit, onFilter: (F) -> Unit, onExercise: (String) -> Unit, onClose: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}, choose: @Composable (Exercise) -> Unit,
) {
    TitleBar(title, onClose, actions = actions)
    SearchField(query, stringResource(R.string.search_exercises), onQuery, Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
    LazyRow(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filters) { Pill(label(it), it == filter, { onFilter(it) }) }
    }
    // New results start at the top.
    key(filter, query) {
        LazyColumn(Modifier.fillMaxWidth(), rememberLazyListState(), PaddingValues(20.dp, 8.dp)) {
            item {
                Text(stringResource(if (choices.isEmpty()) R.string.pick_none else R.string.pick_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(choices, { it.id }) { ExerciseRow(it.id, it.name, it.summary(), { onExercise(it.id) }) { choose(it) } }
        }
    }
}

@Composable
fun UseButton(exercise: Exercise, onUse: () -> Unit) {
    val label = stringResource(R.string.pick_swap, exercise.name)
    TextButton(onUse, Modifier.semantics { contentDescription = label }) { Text(stringResource(R.string.pick_use)) }
}

@Composable
fun Difficulty.label() = stringResource(
    when (this) {
        Difficulty.Similar -> R.string.similar
        Difficulty.Easier -> R.string.easier
        Difficulty.Harder -> R.string.harder
    },
)
