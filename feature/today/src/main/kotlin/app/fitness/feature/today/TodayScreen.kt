package app.fitness.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.model.MuscleGroup
import app.fitness.core.model.groups
import app.fitness.core.player3d.ExerciseScene
import app.fitness.core.ui.Avatar
import app.fitness.core.ui.BodyPicture
import app.fitness.core.ui.LinkButton
import app.fitness.core.ui.LinkRow
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.fullName
import app.fitness.core.ui.greeting
import app.fitness.core.ui.long
import app.fitness.core.ui.title
import java.time.LocalDate

/** One thing to do: the workout of today. [notice] is news about the app itself. [meal] is the next meal. */
@Composable
fun TodayRoute(
    plans: PlanRepository, workouts: WorkoutRepository, diary: DiaryRepository, exercises: ExerciseRepository, preferences: Preferences, files: Exercise3dFiles,
    onDay: (LocalDate) -> Unit, onFinished: (Long) -> Unit, onExercise: (String) -> Unit, onWorkout: () -> Unit, onChoose: () -> Unit,
    onTemplates: () -> Unit, onProfile: () -> Unit, onTracker: () -> Unit, notice: @Composable () -> Unit, meal: @Composable () -> Unit,
) {
    val model = viewModel { TodayViewModel(plans, workouts, diary, exercises, preferences) }
    val state by model.state.collectAsStateWithLifecycle()
    var more by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val now = state ?: return@Column
        Hello(now, onProfile)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            val first = now.workout.exercises.firstOrNull()?.exercise?.let(now.exercises::get)
            when {
                now.training -> Going(now, onWorkout)
                now.done != null -> Done(now, now.done, { onFinished(now.done.startedAt) }, onChoose)
                first != null -> {
                    Box {
                        ExerciseScene(first, files, now.profile.body)
                        // A drag here scrolls the page. The figure can be turned on the page of the exercise.
                        Box(Modifier.matchParentSize().clickable { onExercise(first.id) }.semantics { contentDescription = first.name })
                    }
                    Planned(now, { onDay(now.date) }, { model.start(onWorkout) }, onChoose)
                }
                else -> Nothing(now, onTemplates, onChoose)
            }
            Column(Modifier.padding(horizontal = 20.dp)) { notice() }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LinkRow(stringResource(R.string.extras), null, { more = true })
        }
        if (more) Sheet(stringResource(R.string.extras), null, { more = false }) {
            Column {
                meal()
                Water(now.log, model::write)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LinkRow(stringResource(R.string.more_all), null, { more = false; onTracker() })
            }
            QuietButton(stringResource(UiR.string.close), { more = false }, Modifier.fillMaxWidth())
        }
    }
}

/** All meals of today and the daily tracker. */
@Composable
fun TrackerRoute(
    plans: PlanRepository, workouts: WorkoutRepository, diary: DiaryRepository, exercises: ExerciseRepository, preferences: Preferences,
    onBack: () -> Unit, meals: @Composable () -> Unit,
) {
    val model = viewModel { TodayViewModel(plans, workouts, diary, exercises, preferences) }
    val state by model.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().imePadding()) {
        TitleBar(stringResource(R.string.extras), onBack)
        val now = state ?: return@Column
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 20.dp).navigationBarsPadding()) {
            meals()
            DailyTracker(now, model::write, model::toggle)
        }
    }
}

@Composable
private fun Hello(state: TodayState, onProfile: () -> Unit) =
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding().padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(state.date.long, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(state.part.greeting(state.profile.name), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        }
        val profile = stringResource(UiR.string.profile)
        Box(Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onProfile).padding(8.dp).semantics { contentDescription = profile }) { Avatar(state.profile.name, 44.dp) }
    }

private val Block = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)
private val Wide = Modifier.fillMaxWidth().heightIn(min = 60.dp)

@Composable
private fun Planned(state: TodayState, onOpen: () -> Unit, onStart: () -> Unit, onChoose: () -> Unit) = Column(Block, Arrangement.spacedBy(8.dp)) {
    val workout = state.workout
    Row(Modifier.fillMaxWidth().clickable(onClick = onOpen), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(workout.title(), style = MaterialTheme.typography.headlineLarge)
            val count = workout.exercises.size
            Text(
                pluralStringResource(UiR.plurals.exercises, count, count) + " · " + stringResource(UiR.string.about_minutes, workout.minutes),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        BodyPicture(workout.groups(state.exercises), 100.dp)
    }
    MainButton(stringResource(R.string.start_workout), onStart, Wide)
    LinkButton(stringResource(UiR.string.train_else), onChoose, Modifier.fillMaxWidth())
}

/** A picture, a few words and what to do. */
@Composable
private fun Centered(title: String, text: String?, trained: Set<MuscleGroup>, buttons: @Composable ColumnScope.() -> Unit) =
    Column(Block.padding(top = 20.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        BodyPicture(trained, 210.dp)
        Text(title, Modifier.padding(top = 10.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge)
        if (text != null) Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        buttons()
    }

@Composable
private fun Going(state: TodayState, onWorkout: () -> Unit) = Centered(stringResource(R.string.going), null, state.trained) {
    MainButton(stringResource(R.string.continue_workout), onWorkout, Wide)
}

@Composable
private fun Done(state: TodayState, done: FinishedWorkout, onOpen: () -> Unit, onChoose: () -> Unit) =
    Centered(stringResource(R.string.done_today), state.nextText(), done.groups(state.exercises)) {
        LinkButton(stringResource(R.string.see_workout), onOpen)
        LinkButton(stringResource(UiR.string.train_else), onChoose)
    }

/** A rest day, or no plan yet. */
@Composable
private fun Nothing(state: TodayState, onTemplates: () -> Unit, onChoose: () -> Unit) =
    if (state.hasPlan) Centered(stringResource(UiR.string.rest_day), state.nextText() ?: stringResource(R.string.rest_text), emptySet()) {
        LinkButton(stringResource(UiR.string.train_else), onChoose)
    } else Centered(stringResource(R.string.no_plan), stringResource(R.string.no_plan_text), emptySet()) {
        MainButton(stringResource(R.string.choose_plan), onTemplates, Wide)
        LinkButton(stringResource(UiR.string.train_else), onChoose)
    }

@Composable
private fun TodayState.nextText() = next?.let { (date, workout) ->
    val day = if (date == this.date.plusDays(1)) stringResource(R.string.tomorrow) else date.dayOfWeek.fullName
    stringResource(R.string.next_workout, day, workout.title())
}
