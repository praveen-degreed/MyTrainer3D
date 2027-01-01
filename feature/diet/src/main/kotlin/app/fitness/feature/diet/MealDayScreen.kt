package app.fitness.feature.diet

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.MealRepository
import app.fitness.core.model.Meal
import app.fitness.core.model.MealSlot
import app.fitness.core.model.Region
import app.fitness.core.model.Week
import app.fitness.core.ui.DayEditor
import app.fitness.core.ui.OtherDaySheet
import app.fitness.core.ui.Pill
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.ScopeSheet
import app.fitness.core.ui.SearchField
import app.fitness.core.ui.TitleBar
import java.time.LocalDate
import app.fitness.core.ui.R as UiR

/** The meals of one day, to change or copy. */
@Composable
fun MealDayRoute(date: LocalDate, meals: MealRepository, onClose: () -> Unit) {
    val model = viewModel { MealDayViewModel(date, meals) }
    val state by model.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding().imePadding()) {
        val day = state ?: return@Column
        val picker = day.picker
        if (picker != null) PickMeal(day, picker, model::pick, model::choose) else MealDay(day, model, onClose)
        if (day.pending != null) ScopeSheet(day.thisWeek, { model.commit(it, onClose) }, model::keepEditing)
    }
}

@Composable
private fun MealDay(state: MealDayState, model: MealDayViewModel, onClose: () -> Unit) {
    var copying by rememberSaveable { mutableStateOf(false) }
    DayEditor(state.date, state.edited, model::save, onClose) {
        Column {
            for (slot in MealSlot.entries) MealRow(slot, state.draft[slot], state.food, { model.pick(MealPicker(slot)) }) {
                Icon(painterResource(UiR.drawable.ic_chevron_right), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (state.draft.meals.isNotEmpty()) QuietButton(stringResource(R.string.copy_meals), { copying = true }, Modifier.fillMaxWidth())
    }
    if (copying) OtherDaySheet(
        stringResource(UiR.string.copy_title), stringResource(R.string.copy_meals_text), state.date.dayOfWeek,
        { state.food.summary(state.plan.day(Week.of(state.date), it)) }, { copying = false; model.copyTo(it) }, { copying = false },
    )
}

@Composable
private fun PickMeal(state: MealDayState, picker: MealPicker, onChange: (MealPicker?) -> Unit, onChoose: (Meal?) -> Unit) {
    BackHandler { onChange(null) }
    TitleBar(picker.slot.label(), { onChange(null) })
    SearchField(picker.query, stringResource(R.string.meal_search), { onChange(picker.copy(query = it)) }, Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(Region.entries) { Pill(it.label(), it == picker.region, { onChange(picker.copy(region = it)) }) }
    }
    val own = picker.query.trim()
    val choices = state.choices
    // New results start at the top.
    key(picker) {
        LazyColumn(Modifier.fillMaxWidth(), rememberLazyListState(), PaddingValues(20.dp, 8.dp)) {
            if (own.isNotEmpty()) item { Choice(stringResource(R.string.meal_own, own), stringResource(R.string.own_meal)) { onChoose(Meal(own = own)) } }
            if (choices.isEmpty()) item { Text(stringResource(R.string.meal_none), Modifier.padding(vertical = 12.dp), MaterialTheme.colorScheme.onSurfaceVariant) }
            items(choices, { it.id }) { dish ->
                Choice(dish.name, listOf(dish.portion, dish.kind.label(), dish.region.label()).joinToString(" · ")) { onChoose(Meal(dish.id)) }
            }
            if (own.isEmpty() && state.draft[picker.slot] != null) item { Choice(stringResource(R.string.meal_clear), stringResource(R.string.meal_clear_hint)) { onChoose(null) } }
            item {
                val text = if (picker.anyFood) R.string.meal_mine else R.string.meal_any
                QuietButton(stringResource(text), { onChange(picker.copy(anyFood = !picker.anyFood)) }, Modifier.fillMaxWidth().padding(vertical = 12.dp))
            }
        }
    }
}

@Composable
private fun Choice(name: String, detail: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 64.dp).padding(vertical = 8.dp), Arrangement.Center) {
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
