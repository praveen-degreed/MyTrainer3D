package app.fitness.feature.diet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.MealRepository
import app.fitness.core.model.Diary
import app.fitness.core.model.Food
import app.fitness.core.model.Meal
import app.fitness.core.model.MealSlot
import app.fitness.core.model.Week
import app.fitness.core.model.next
import app.fitness.core.ui.DayRow
import app.fitness.core.ui.LinkRow
import app.fitness.core.ui.Tick
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** The meals of today with a box to tick. Shows nothing without a diet chart. */
@Composable
fun MealsToday(meals: MealRepository, diary: DiaryRepository, onDay: (LocalDate) -> Unit) {
    val model = viewModel { DietViewModel(meals) }
    val state by model.state.collectAsStateWithLifecycle()
    val written by diary.diary.collectAsStateWithLifecycle(Diary())
    val (today, plan, food) = state ?: return
    if (!plan.on) return
    val day = plan.day(today)
    Text(stringResource(R.string.meals_today), Modifier.padding(top = 16.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
    for (slot in MealSlot.entries) MealRow(slot, day[slot], food, { onDay(today) }) {
        if (day[slot] != null) Tick(slot in written[today].eaten, stringResource(R.string.eaten, slot.label())) { diary.change(today) { it.toggle(slot) } }
    }
}

/** The next planned meal of today. Shows nothing without a diet chart, or when nothing is left. */
@Composable
fun NextMeal(meals: MealRepository, diary: DiaryRepository, onDay: (LocalDate) -> Unit) {
    val model = viewModel { DietViewModel(meals) }
    val state by model.state.collectAsStateWithLifecycle()
    val written by diary.diary.collectAsStateWithLifecycle(Diary())
    val (today, plan, food) = state ?: return
    if (!plan.on) return
    val day = plan.day(today)
    val slot = day.next(LocalTime.now(), written[today].eaten) ?: return
    MealRow(slot, day[slot], food, { onDay(today) }) { Tick(false, stringResource(R.string.eaten, slot.label())) { diary.change(today) { it.toggle(slot) } } }
}

/** The diet chart that is in use. */
@Composable
fun DietRow(meals: MealRepository, onOpen: () -> Unit) {
    val model = viewModel { DietViewModel(meals) }
    val state by model.state.collectAsStateWithLifecycle()
    val plan = state?.plan ?: return
    LinkRow(stringResource(R.string.diet_title), if (plan.on) plan.kind.label() else stringResource(R.string.diet_none), onOpen)
}

/** The meals of a week, one row for each day. */
@Composable
fun MealWeek(week: Week, meals: MealRepository, onDay: (LocalDate) -> Unit) {
    val model = viewModel { DietViewModel(meals) }
    val state by model.state.collectAsStateWithLifecycle()
    val (today, plan, food) = state ?: return
    for (day in DayOfWeek.entries) {
        val date = week.date(day)
        val planned = plan.day(week, day)
        val others = listOfNotNull(planned[MealSlot.Breakfast], planned[MealSlot.Dinner]).joinToString(" · ") { food.nameOf(it) }
        val empty = planned.meals.isEmpty()
        DayRow(
            date, date == today, food.summary(planned), if (empty) stringResource(R.string.no_meals_hint) else others, { onDay(date) },
            changed = plan.schedule.isChanged(week, day), quiet = empty,
        )
    }
}

/** One meal of a day. [action] is at the end of the row. */
@Composable
internal fun MealRow(slot: MealSlot, meal: Meal?, food: Food, onClick: () -> Unit, action: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f).clickable(onClick = onClick).heightIn(min = 76.dp).padding(vertical = 8.dp), Arrangement.Center) {
            val quiet = MaterialTheme.colorScheme.onSurfaceVariant
            Text(slot.label(), color = quiet, style = MaterialTheme.typography.bodyMedium)
            Text(food.title(meal), color = if (meal == null) quiet else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
            val portion = food.portion(meal)
            if (portion.isNotEmpty()) Text(portion, color = quiet, style = MaterialTheme.typography.bodyMedium)
        }
        action()
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
