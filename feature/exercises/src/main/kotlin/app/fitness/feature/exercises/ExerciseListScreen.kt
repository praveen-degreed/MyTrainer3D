package app.fitness.feature.exercises

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.download.DownloadState
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.model.Exercise
import app.fitness.core.model.ExerciseSection
import app.fitness.core.model.GroupBy
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.Pill
import app.fitness.core.ui.R as UiR

private const val PREVIEW = 5
private val Side = 20.dp

@Composable
fun ExerciseListRoute(
    repository: ExerciseRepository, preferences: Preferences, files: Exercise3dFiles,
    onExercise: (String) -> Unit, onGetFiles: () -> Unit, onAbout: () -> Unit,
) {
    val model = viewModel { ExerciseListViewModel(repository, preferences) }
    val state by model.state.collectAsStateWithLifecycle()
    val filter by model.filter.collectAsStateWithLifecycle()
    val download by files.state.collectAsStateWithLifecycle()
    ExerciseListScreen(state, filter, download, model::search, model::groupBy, model::show, onExercise, onGetFiles, onAbout)
}

@Composable
internal fun ExerciseListScreen(
    state: ExerciseListState, filter: ExerciseFilter, download: DownloadState,
    onSearch: (String) -> Unit, onGroupBy: (GroupBy) -> Unit, onSection: (ExerciseFilter.Section?) -> Unit,
    onExercise: (String) -> Unit, onGetFiles: () -> Unit, onAbout: () -> Unit,
) {
    val list = rememberLazyListState()
    // New results start at the top. Coming back from an exercise does not. The list would otherwise follow the row it showed before.
    var shown by rememberSaveable { mutableStateOf(state.filter.toString()) }
    LaunchedEffect(state.filter, state.loading) {
        if (state.loading || shown == state.filter.toString()) return@LaunchedEffect
        list.scrollToItem(0)
        shown = state.filter.toString()
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(Modifier.padding(start = Side, end = 8.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.exercises_title), Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            IconAction(UiR.drawable.ic_info, stringResource(R.string.about), onAbout)
        }
        Search(filter.query, onSearch)
        Groupings(filter.by, onGroupBy)
        if (filter.by != GroupBy.Saved) Sections(state.keys, filter, onSection)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), list, WindowInsets.navigationBars.asPaddingValues()) {
            if (download !is DownloadState.Ready) item(key = "files") { FilesNotice(download, onGetFiles) }
            for (section in state.sections) section(section, state.filter, { onSection(ExerciseFilter.Section(section.key)) }, onExercise)
            if (!state.loading && state.sections.isEmpty()) item(key = "nothing") {
                val text = if (filter.query.isBlank()) stringResource(R.string.exercises_none_saved)
                else stringResource(R.string.exercises_none_found, filter.query.trim())
                Text(text, Modifier.padding(Side), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private fun LazyListScope.section(
    section: ExerciseSection, filter: ExerciseFilter, onSeeAll: () -> Unit, onExercise: (String) -> Unit,
) {
    val complete = filter.section != null || filter.by == GroupBy.Saved
    val shown = if (complete) section.exercises else section.exercises.take(PREVIEW)
    item(key = "title ${section.key}", contentType = "title") {
        Text(
            stringResource(R.string.section_title, filter.by.label(section.key), section.exercises.size),
            Modifier.padding(start = Side, end = Side, top = 16.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium,
        )
    }
    items(shown, key = { it.id }, contentType = { "exercise" }) {
        ExerciseRow(it.id, it.name, it.summary(), { onExercise(it.id) }, Modifier.padding(horizontal = Side))
    }
    if (shown.size < section.exercises.size) item(key = "more ${section.key}", contentType = "more") {
        TextButton(onSeeAll, Modifier.padding(horizontal = 8.dp).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.section_see_all, section.exercises.size))
        }
    }
}

@Composable
private fun Search(query: String, onSearch: (String) -> Unit) = OutlinedTextField(
    query, onSearch, Modifier.fillMaxWidth().padding(horizontal = Side, vertical = 8.dp),
    placeholder = { Text(stringResource(R.string.exercises_search)) },
    trailingIcon = if (query.isEmpty()) null else {
        { IconAction(UiR.drawable.ic_close, stringResource(R.string.exercises_clear_search), { onSearch("") }) }
    },
    singleLine = true, shape = RoundedCornerShape(12.dp),
)

@Composable
private fun Groupings(selected: GroupBy, onSelect: (GroupBy) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Side), Arrangement.spacedBy(18.dp)) {
        for (by in GroupBy.entries) {
            val on = by == selected
            val line = MaterialTheme.colorScheme.primary
            Box(
                Modifier.heightIn(min = 48.dp).selectable(on, role = Role.Tab) { onSelect(by) }.drawBehind {
                    val y = size.height - 1.5.dp.toPx()
                    if (on) drawLine(line, Offset(0f, y), Offset(size.width, y), 3.dp.toPx())
                },
                Alignment.Center,
            ) {
                Text(
                    stringResource(by.title), style = MaterialTheme.typography.labelLarge,
                    color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun Sections(keys: List<String?>, filter: ExerciseFilter, onSelect: (ExerciseFilter.Section?) -> Unit) {
    LazyRow(
        Modifier.fillMaxWidth(), contentPadding = PaddingValues(Side, 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Pill(stringResource(R.string.value_all), filter.section == null, { onSelect(null) }) }
        items(keys) { key ->
            val section = ExerciseFilter.Section(key)
            Pill(filter.by.label(key), filter.section == section, { onSelect(section) })
        }
    }
}

@Composable
private fun FilesNotice(download: DownloadState, onClick: () -> Unit) {
    Text(
        download.notice(), Modifier.fillMaxWidth().padding(horizontal = Side, vertical = 4.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(16.dp),
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
internal fun DownloadState.notice() =
    if (this is DownloadState.Running) stringResource(R.string.files_running, (doneBytes * 100 / totalBytes).toInt()) else stringResource(R.string.files_missing)

@get:StringRes
private val GroupBy.title
    get() = when (this) {
        GroupBy.Muscle -> R.string.by_muscle
        GroupBy.Equipment -> R.string.by_equipment
        GroupBy.Level -> R.string.by_level
        GroupBy.Movement -> R.string.by_movement
        GroupBy.Saved -> R.string.by_saved
    }

/** The words for a section of this grouping. */
@Composable
private fun GroupBy.label(key: String?) =
    key ?: stringResource(if (this == GroupBy.Level) R.string.level_not_set else R.string.value_not_set)

@Composable
private fun Exercise.summary() = listOfNotNull(
    trainedMuscles.first().name, equipment.joinToString().ifEmpty { null }, level?.name ?: stringResource(R.string.level_not_set),
).joinToString(" · ")
