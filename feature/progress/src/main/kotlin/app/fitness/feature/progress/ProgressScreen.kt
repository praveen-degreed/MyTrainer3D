package app.fitness.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.WEEKLY_MINUTES
import app.fitness.core.model.Week
import app.fitness.core.ui.Pill
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.ShareBar
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.short
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

/** Every chart, and the way to all past workouts. */
@Composable
fun ChartsRoute(workouts: WorkoutRepository, diary: DiaryRepository, exercises: ExerciseRepository, onHistory: () -> Unit, onBack: () -> Unit) {
    val model = viewModel { ProgressViewModel(workouts, diary, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        TitleBar(stringResource(R.string.charts), onBack)
        val now = state ?: return@Column
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Weeks(now)
            Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp).navigationBarsPadding()) {
                QuietButton(stringResource(UiR.string.past_workouts), onHistory, Modifier.fillMaxWidth().padding(top = 20.dp))
                Sets(now)
                BestWeights(now.lifts)
                Heading(R.string.minutes_title)
                ShareBar(stringResource(R.string.minutes_label), now.minutes / WEEKLY_MINUTES.toFloat(), value = "${now.minutes}")
                Hint(stringResource(R.string.minutes_text, now.minutes, WEEKLY_MINUTES))
                Heading(R.string.body_title)
                if (now.bodyWeights.isEmpty()) Hint(stringResource(R.string.body_empty)) else WeightChart(now.bodyWeights)
            }
        }
    }
}

@Composable
private fun Weeks(state: ProgressState) = Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondary).padding(20.dp)) {
    val ink = MaterialTheme.colorScheme.onSecondary
    if (state.weeks == 0) Text(stringResource(R.string.weeks_none), Modifier.padding(top = 8.dp), ink)
    else Row(Modifier.padding(top = 4.dp).semantics(mergeDescendants = true) {}, Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Text("${state.weeks}", color = ink, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 84.sp, lineHeight = 84.sp))
        Text(pluralStringResource(R.plurals.weeks, state.weeks), Modifier.weight(1f), ink)
    }
    val first = (Week.of(state.today) + (1 - CALENDAR_WEEKS)).date(DayOfWeek.MONDAY)
    val days = List(CALENDAR_WEEKS * 7) { first.plusDays(it.toLong()) }
    val count = days.count { it in state.trained }
    val label = pluralStringResource(R.plurals.calendar_label, count, count)
    Column(Modifier.padding(top = 16.dp).clearAndSetSemantics { contentDescription = label }, Arrangement.spacedBy(6.dp)) {
        for (week in days.chunked(7)) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (day in week) CalendarDay(day, day in state.trained, day == state.today, Modifier.weight(1f))
        }
    }
    Text(stringResource(R.string.calendar, days.first().short, days.last().short), Modifier.padding(top = 10.dp), ink, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun CalendarDay(day: LocalDate, trained: Boolean, today: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier.heightIn(min = 34.dp).background(if (trained) colors.primary else colors.secondary, shape).border(2.dp, if (today) colors.onSecondary else if (trained) colors.primary else colors.secondary, shape),
        Alignment.Center,
    ) {
        Text(
            "${day.dayOfMonth}", color = if (trained || today) colors.onSecondary else colors.outline,
            fontWeight = if (trained) FontWeight.SemiBold else FontWeight.Normal, style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Sets(state: ProgressState) {
    Heading(R.string.sets_title)
    val most = (state.sets.values.maxOrNull() ?: 0.0).coerceAtLeast(12.0)
    for ((group, sets) in state.sets) ShareBar(group.name, (sets / most).toFloat(), value = "${sets.roundToInt()}")
    Hint(stringResource(R.string.sets_hint))
}

@Composable
private fun BestWeights(lifts: List<ProgressState.Lift>) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    Heading(R.string.best_title)
    val lift = lifts.getOrNull(index) ?: lifts.firstOrNull() ?: return Hint(stringResource(R.string.best_empty))
    LazyRow(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(lifts) { i, it -> Pill(it.name, it == lift, { index = i }) }
    }
    WeightChart(lift.weights)
}

@Composable
private fun Heading(text: Int) =
    Text(stringResource(text), Modifier.padding(top = 24.dp, bottom = 6.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)

@Composable
private fun Hint(text: String) = Text(text, Modifier.padding(top = 4.dp), MaterialTheme.colorScheme.onSurfaceVariant)

private const val CALENDAR_WEEKS = 5
