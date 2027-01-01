package app.fitness.feature.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.download.DownloadState
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.model.Body
import app.fitness.core.model.Exercise
import app.fitness.core.model.FinishedWorkout
import app.fitness.core.player3d.ExerciseStage
import app.fitness.core.ui.ExercisePicture
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.Pill
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Segments
import app.fitness.core.ui.ShareBar
import app.fitness.core.ui.long
import app.fitness.core.ui.text
import java.io.File
import app.fitness.core.ui.R as UiR

/** Leaves room for the text on a small or turned phone. */
private val stageHeight
    @Composable get() = with(LocalDensity.current) { (LocalWindowInfo.current.containerSize.height * 0.42f).toDp() }.coerceAtMost(360.dp)

@Composable
fun ExerciseRoute(id: String, repository: ExerciseRepository, preferences: Preferences, workouts: WorkoutRepository, files: Exercise3dFiles, onBack: () -> Unit, onGetFiles: () -> Unit, onAddToPlan: (() -> Unit)?) {
    val model = viewModel(key = id) { ExerciseViewModel(id, repository, preferences, workouts) }
    val state by model.state.collectAsStateWithLifecycle()
    val download by files.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        state?.let { ExerciseScreen(it, files.folder, download, onBack, model::toggleSaved, model::show, onGetFiles, onAddToPlan) }
    }
}

/** [onAddToPlan] is null when the exercise was opened while planning a day. */
@Composable
internal fun ExerciseScreen(
    state: ExerciseState, files: File?, download: DownloadState,
    onBack: () -> Unit, onSave: () -> Unit, onBody: (Body) -> Unit, onGetFiles: () -> Unit, onAddToPlan: (() -> Unit)?,
) {
    val exercise = state.exercise
    val is3d = download is DownloadState.Ready
    /** Index of the mistake on screen, or -1 for the correct form. */
    var wrong by rememberSaveable { mutableStateOf(-1) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding()) {
            TopBar(state.saved, onBack, onSave)
            if (is3d) Stage3d(state, files, exercise.mistakes.getOrNull(wrong), onBody) else StagePicture(exercise, download, onGetFiles)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp).navigationBarsPadding()) {
            Text(exercise.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            Text(exercise.facts(), Modifier.padding(top = 2.dp, bottom = 14.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (onAddToPlan != null) QuietButton(stringResource(R.string.add_to_plan), onAddToPlan, Modifier.fillMaxWidth().padding(bottom = 10.dp))
            if (is3d) Form(exercise.mistakes, wrong) { wrong = it }
            Heading(R.string.muscles_worked)
            for (muscle in exercise.trainedMuscles.take(5)) ShareBar(muscle.name, muscle.share)
            if (!is3d) {
                Heading(R.string.avoid_mistakes)
                for (mistake in exercise.mistakes) Text(mistake.label, Modifier.padding(vertical = 3.dp))
            }
            state.last?.let { LastTime(it, exercise.id) }
            Heading(R.string.how_to)
            if (exercise.steps.isEmpty()) Text(stringResource(R.string.how_to_missing))
            exercise.steps.forEachIndexed { i, step -> Text(stringResource(R.string.step, i + 1, step), Modifier.padding(vertical = 4.dp)) }
        }
    }
}

@Composable
private fun TopBar(saved: Boolean, onBack: () -> Unit, onSave: () -> Unit) = Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), Arrangement.SpaceBetween) {
    IconAction(UiR.drawable.ic_back, stringResource(UiR.string.back), onBack)
    IconAction(
        if (saved) UiR.drawable.ic_heart_filled else UiR.drawable.ic_heart, stringResource(if (saved) R.string.unsave else R.string.save_exercise), onSave,
        tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun Stage3d(state: ExerciseState, files: File?, mistake: Exercise.Mistake?, onBody: (Body) -> Unit) {
    var playing by rememberSaveable { mutableStateOf(true) }
    var slow by rememberSaveable { mutableStateOf(false) }
    ExerciseStage(state.exercise, files, state.body, Modifier.fillMaxWidth().height(stageHeight), playing, if (slow) 0.5f else 1f, mistake)
    Text(
        stringResource(R.string.stage_hint), Modifier.fillMaxWidth(), MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium,
    )
    // With large text the bodies move to a second line.
    FlowRow(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), Arrangement.SpaceBetween, Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuietButton(stringResource(if (playing) R.string.pause else R.string.play), { playing = !playing }, Modifier.widthIn(min = 92.dp))
            val speed = stringResource(if (slow) R.string.speed_slow else R.string.speed_normal)
            val speedLabel = stringResource(R.string.speed_label, speed)
            QuietButton(speed, { slow = !slow }, Modifier.semantics { contentDescription = speedLabel })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (body in Body.entries) {
                Pill(stringResource(if (body == Body.Male) R.string.body_male else R.string.body_female), body == state.body, { onBody(body) })
            }
        }
    }
}

@Composable
private fun StagePicture(exercise: Exercise, download: DownloadState, onGetFiles: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(stageHeight), Alignment.Center) { ExercisePicture(exercise.id, Modifier.fillMaxSize()) }
    Text(
        download.notice(), Modifier.fillMaxWidth().clickable(onClick = onGetFiles).padding(16.dp),
        textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun Form(mistakes: List<Exercise.Mistake>, wrong: Int, onWrong: (Int) -> Unit) {
    Segments(
        listOf(false, true), wrong >= 0, { stringResource(if (it) R.string.form_wrong else R.string.form_correct) }, { onWrong(if (it) 0 else -1) },
        selectedColor = if (wrong >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
    )
    if (wrong >= 0) Column(Modifier.padding(top = 10.dp), Arrangement.spacedBy(6.dp)) {
        mistakes.forEachIndexed { i, mistake -> Pill(mistake.label, i == wrong, { onWrong(i) }) }
    }
}

@Composable
private fun LastTime(workout: FinishedWorkout, exercise: String) {
    val done = workout.exercises.first { it.exercise == exercise }
    Heading(UiR.string.last_time)
    Text(workout.date.long, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(done.sets.map { it.text(done.unit) }.joinToString(", "))
}

@Composable
private fun Heading(text: Int) =
    Text(stringResource(text), Modifier.padding(top = 24.dp, bottom = 6.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)

@Composable
private fun Exercise.facts() =
    listOfNotNull(equipment.joinToString().ifEmpty { null }, level?.name ?: stringResource(UiR.string.level_not_set), movement).joinToString(" · ")
