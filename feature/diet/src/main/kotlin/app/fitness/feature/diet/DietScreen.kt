package app.fitness.feature.diet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.MealRepository
import app.fitness.core.model.Food
import app.fitness.core.model.FoodKind
import app.fitness.core.model.Meal
import app.fitness.core.model.MealChart
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.R as UiR

/** The ready-made charts, and the switch to turn meals off. */
@Composable
fun DietRoute(meals: MealRepository, onClose: () -> Unit) {
    val model = viewModel { DietViewModel(meals) }
    val state by model.state.collectAsStateWithLifecycle()
    /** The chart that waits for a yes, because it replaces other meals. */
    var asking by rememberSaveable { mutableStateOf<FoodKind?>(null) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding()) {
        TitleBar(stringResource(R.string.diet_title), onClose)
        val (_, plan, food) = state ?: return@Column
        val hasMeals = !plan.schedule.isEmpty
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 20.dp)) {
            Text(stringResource(R.string.diet_intro), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                stringResource(R.string.diet_ask),
                Modifier.padding(vertical = 14.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp)).padding(16.dp),
            )
            for (chart in food.charts) Chart(chart, food, inUse = plan.on && plan.kind == chart.kind) {
                if (hasMeals) asking = chart.kind else model.use(chart, onClose)
            }
            Text(stringResource(R.string.diet_sample), Modifier.padding(top = 16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
            val wide = Modifier.fillMaxWidth().padding(top = 20.dp)
            if (plan.on) QuietButton(stringResource(R.string.diet_off), { model.show(false, onClose) }, wide)
            else if (hasMeals) QuietButton(stringResource(R.string.diet_on), { model.show(true, onClose) }, wide)
        }
        val chart = food.charts.find { it.kind == asking } ?: return@Column
        Sheet(stringResource(R.string.diet_replace, chart.kind.label()), stringResource(R.string.diet_replace_text), { asking = null }) {
            MainButton(stringResource(R.string.diet_replace_yes), { model.use(chart, onClose) }, Modifier.fillMaxWidth())
            QuietButton(stringResource(UiR.string.not_now), { asking = null }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Chart(chart: MealChart, food: Food, inUse: Boolean, onUse: () -> Unit) {
    val name = chart.kind.label()
    val examples = chart.days.first().take(2).joinToString(" · ") { food.nameOf(Meal(it)) }
    val label = stringResource(R.string.diet_use_label, name)
    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(vertical = 10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text(if (inUse) stringResource(R.string.diet_in_use, examples) else examples, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        QuietButton(stringResource(R.string.diet_use), onUse, Modifier.semantics { contentDescription = label })
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
