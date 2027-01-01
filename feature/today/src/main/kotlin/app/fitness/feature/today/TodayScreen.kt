package app.fitness.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.player3d.ExerciseScene
import app.fitness.core.ui.Avatar
import app.fitness.core.ui.ExerciseRow
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.amount
import app.fitness.core.ui.greeting
import app.fitness.core.ui.long
import app.fitness.core.ui.shortName
import app.fitness.core.ui.target
import app.fitness.core.ui.title
import java.time.LocalDate
import app.fitness.core.ui.R as UiR

/** [notice] is news about the app itself. [meals] are the meals of today. */
@Composable
fun TodayRoute(
    plans: PlanRepository, workouts: WorkoutRepository, diary: DiaryRepository, exercises: ExerciseRepository, preferences: Preferences, files: Exercise3dFiles,
    onDay: (LocalDate) -> Unit, onFinished: (Long) -> Unit, onExercise: (String) -> Unit, onWorkout: () -> Unit,
    onTemplates: () -> Unit, onProfile: () -> Unit, notice: @Composable () -> Unit, meals: @Composable () -> Unit,
) {
    val model = viewModel { TodayViewModel(plans, workouts, diary, exercises, preferences) }
    val state by model.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        val now = state ?: return@Column
        val today = now.today
        // Keeps the text from running under the clock of the phone.
        Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding())
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)) {
                Row(Modifier.padding(start = 20.dp, end = 8.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(now.date.long, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(now.part.greeting(now.profile.name), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                    }
                    val profile = stringResource(UiR.string.profile)
                    Box(Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onProfile).padding(8.dp).semantics { contentDescription = profile }) { Avatar(now.profile.name, 44.dp) }
                }
                WeekStrip(now) { day -> day.done?.let { onFinished(it.startedAt) } ?: onDay(day.date) }
                val first = (today.done?.exercises?.first()?.exercise ?: today.workout.exercises.firstOrNull()?.exercise)?.let(now.exercises::get)
                if (first != null) Box {
                    ExerciseScene(first, files, now.profile.body)
                    // A drag here scrolls the page. The figure can be turned on the page of the exercise.
                    Box(Modifier.matchParentSize().clickable { onExercise(first.id) }.semantics { contentDescription = first.name })
                }
                Workout(now, { model.start(onWorkout) }, onWorkout, onFinished, onTemplates)
            }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                notice()
                if (today.done == null) for (item in today.workout.exercises) {
                    ExerciseRow(item.exercise, now.exercises[item.exercise]?.name.orEmpty(), item.target(), { onExercise(item.exercise) })
                }
                meals()
                DailyTracker(now, model::write, model::toggle)
            }
        }
    }
}

/** A ring is a planned workout, a filled dot a finished one. */
@Composable
private fun WeekStrip(state: TodayState, onDay: (TodayState.Day) -> Unit) = Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
    val colors = MaterialTheme.colorScheme
    for (day in state.week) {
        val here = day.date == state.date
        val ink = if (here) colors.onSecondary else colors.onSurface
        val label = stringResource(if (day.done != null) R.string.strip_done else if (day.workout.isRest) R.string.strip_rest else R.string.strip_planned, day.date.long)
        Column(
            Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (here) colors.secondary else Color.Transparent).clickable { onDay(day) }
                .heightIn(min = 62.dp).padding(vertical = 7.dp).clearAndSetSemantics { contentDescription = label; onClick { onDay(day); true } },
            Arrangement.spacedBy(2.dp), Alignment.CenterHorizontally,
        ) {
            Text(day.date.dayOfWeek.shortName, color = ink, softWrap = false, overflow = TextOverflow.Visible, style = MaterialTheme.typography.bodyMedium)
            Text("${day.date.dayOfMonth}", color = ink, style = MaterialTheme.typography.headlineMedium)
            val dot = Modifier.size(9.dp)
            if (day.done != null) Box(dot.background(colors.primary, CircleShape))
            else if (!day.workout.isRest) Box(dot.border(2.dp, ink, CircleShape))
            else Box(dot)
        }
    }
}

@Composable
private fun Workout(state: TodayState, onStart: () -> Unit, onContinue: () -> Unit, onFinished: (Long) -> Unit, onTemplates: () -> Unit) =
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), Arrangement.spacedBy(4.dp)) {
        val (_, workout, done) = state.today
        val title = done?.title() ?: if (!workout.isRest) workout.title() else stringResource(if (state.hasPlan) UiR.string.rest_day else R.string.no_plan)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(
            when {
                done != null -> stringResource(R.string.done_text)
                !workout.isRest -> workout.amount()
                else -> stringResource(if (state.hasPlan) R.string.rest_text else R.string.no_plan_text)
            },
        )
        val button = Modifier.fillMaxWidth().padding(top = 8.dp)
        when {
            state.training -> MainButton(stringResource(R.string.continue_workout), onContinue, button)
            done != null -> QuietButton(stringResource(R.string.see_workout), { onFinished(done.startedAt) }, button)
            !workout.isRest -> MainButton(stringResource(R.string.start_workout), onStart, button)
            !state.hasPlan -> MainButton(stringResource(R.string.choose_plan), onTemplates, button)
        }
    }
