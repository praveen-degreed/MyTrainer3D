package app.fitness.feature.plan

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.model.Level
import app.fitness.core.model.WorkoutTemplate
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.Pill
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.amount
import app.fitness.core.ui.shortName
import app.fitness.core.ui.target
import app.fitness.core.ui.title
import java.time.DayOfWeek
import app.fitness.core.ui.R as UiR

/** Which templates to show. */
private enum class Show(val level: Level? = null) { All, Beginner(Level.Beginner), Intermediate(Level.Intermediate), Advanced(Level.Advanced), Home }

@Composable
fun TemplatesRoute(plans: PlanRepository, exercises: ExerciseRepository, onTemplate: (String) -> Unit, onBack: () -> Unit) {
    val model = viewModel { TemplatesViewModel(plans, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    Page(stringResource(R.string.templates_title), onBack) { state?.let { TemplatesScreen(it.templates, onTemplate) } }
}

@Composable
fun TemplateRoute(id: String, plans: PlanRepository, exercises: ExerciseRepository, onExercise: (String) -> Unit, onUsed: () -> Unit, onBack: () -> Unit) {
    val model = viewModel { TemplatesViewModel(plans, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    val template = state?.templates?.find { it.id == id }
    val context = LocalContext.current
    Page(template?.name.orEmpty(), onBack) {
        if (template == null) return@Page
        val used = stringResource(R.string.template_used, template.name)
        TemplateScreen(
            template, { state?.exercises?.get(it)?.name ?: it }, onExercise, { model.delete(id, onBack) },
            { nextWeek ->
                model.use(template, nextWeek) {
                    Toast.makeText(context, used, Toast.LENGTH_SHORT).show()
                    onUsed()
                }
            },
        )
    }
}

@Composable
private fun Page(title: String, onBack: () -> Unit, content: @Composable () -> Unit) =
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding()) {
        TitleBar(title, onBack)
        content()
    }

@Composable
private fun TemplatesScreen(templates: List<WorkoutTemplate>, onTemplate: (String) -> Unit) {
    var show by rememberSaveable { mutableStateOf(Show.All) }
    LazyRow(contentPadding = PaddingValues(20.dp, 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(Show.entries) { Pill(it.label(), it == show, { show = it }) }
    }
    val sections = templates.filter { show == Show.All || if (show == Show.Home) it.home else it.level == show.level }.groupBy { it.level }
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp)) {
        for ((level, shown) in sections) {
            item { Heading(level?.name ?: stringResource(R.string.templates_mine)) }
            items(shown, { it.id }) { ExerciseRow(it.picture(), it.name, it.facts(), { onTemplate(it.id) }) }
        }
        item { Text(stringResource(R.string.templates_note), Modifier.padding(top = 20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun Show.label() = when (this) {
    Show.All -> stringResource(R.string.all)
    Show.Home -> stringResource(R.string.home)
    else -> name
}

private fun WorkoutTemplate.picture() = days.first { !it.isRest }.exercises.first().exercise

@Composable
private fun Heading(text: String) =
    Text(text, Modifier.padding(top = 18.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)

@Composable
private fun TemplateScreen(
    template: WorkoutTemplate, nameOf: (String) -> String, onExercise: (String) -> Unit, onDelete: () -> Unit, onUse: (nextWeek: Boolean) -> Unit,
) {
    var using by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    val own = template.level == null
    Column {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(20.dp, 8.dp)) {
            item {
                Text(listOfNotNull(template.level?.name, template.facts()).joinToString(" · "), style = MaterialTheme.typography.titleMedium)
                if (template.suits.isNotEmpty()) Text(template.suits, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            template.days.forEachIndexed { i, day ->
                if (day.isRest) return@forEachIndexed
                item {
                    Heading("${DayOfWeek.entries[i].shortName}: ${day.title()}")
                    Text(day.amount(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(day.exercises) { ExerciseRow(it.exercise, nameOf(it.exercise), it.target(), { onExercise(it.exercise) }) }
            }
            if (own) item { QuietButton(stringResource(R.string.template_delete), { deleting = true }, Modifier.fillMaxWidth().padding(top = 20.dp)) }
        }
        MainButton(stringResource(R.string.template_use), { using = true }, Modifier.fillMaxWidth().padding(20.dp, 12.dp))
    }
    if (using) Sheet(stringResource(R.string.template_use_title, template.name), stringResource(R.string.template_use_text), { using = false }) {
        MainButton(stringResource(R.string.template_start_today), { onUse(false) }, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.template_start_next), { onUse(true) }, Modifier.fillMaxWidth())
        QuietButton(stringResource(UiR.string.not_now), { using = false }, Modifier.fillMaxWidth())
    }
    if (deleting) Sheet(stringResource(R.string.template_delete_title, template.name), stringResource(R.string.template_delete_text), { deleting = false }) {
        MainButton(stringResource(UiR.string.delete), onDelete, Modifier.fillMaxWidth())
        QuietButton(stringResource(UiR.string.not_now), { deleting = false }, Modifier.fillMaxWidth())
    }
}
