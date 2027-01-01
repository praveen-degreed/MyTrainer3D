package app.fitness.feature.workout

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.download.DownloadState
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.model.Difficulty
import app.fitness.core.model.Goal
import app.fitness.core.model.difficulties
import app.fitness.core.player3d.ExerciseStage
import app.fitness.core.ui.ExercisePicker
import app.fitness.core.ui.ExercisePicture
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.UseButton
import app.fitness.core.ui.label
import app.fitness.core.ui.short
import app.fitness.core.ui.text
import kotlinx.coroutines.delay
import app.fitness.core.ui.R as UiR

/** [onFinished] gets the key of the saved workout. */
@Composable
fun WorkoutRoute(
    workouts: WorkoutRepository, exercises: ExerciseRepository, preferences: Preferences, files: Exercise3dFiles,
    onExercise: (String) -> Unit, onFinished: (Long) -> Unit, onClose: () -> Unit,
) {
    val model = viewModel { WorkoutViewModel(workouts, exercises, preferences) }
    val state by model.state.collectAsStateWithLifecycle()
    val swap by model.swap.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { if (model.isOver()) onClose() }
    AskForNotifications()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val now = state ?: return@Column
        RunTimer(now, model)
        val open = swap
        if (open != null) SwapScreen(now, open, model, onExercise) else WorkoutScreen(now, files, model, onExercise, onFinished, onClose)
    }
}

/** Without it the timer still buzzes, but the lock screen shows no countdown. */
@Composable
private fun AskForNotifications() {
    var asked by rememberSaveable { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (!asked && Build.VERSION.SDK_INT >= 33) ask.launch(Manifest.permission.POST_NOTIFICATIONS)
        asked = true
    }
}

@Composable
private fun RunTimer(state: WorkoutState, model: WorkoutViewModel) {
    val context = LocalContext.current
    val timer = state.session.timer
    LifecycleStartEffect(timer) {
        if (timer != null) TimerService.start(context)
        onStopOrDispose {}
    }
    // The service ends the timer. This is for the case that Android stopped the service.
    LaunchedEffect(timer) {
        if (timer == null) return@LaunchedEffect
        delay(timer.endsAt - System.currentTimeMillis() + 3_000)
        model.change { it.timerEnded(timer, System.currentTimeMillis()) }
    }
}

@Composable
private fun SwapScreen(state: WorkoutState, swap: Swap, model: WorkoutViewModel, onExercise: (String) -> Unit) = Column(Modifier.statusBarsPadding().navigationBarsPadding().imePadding()) {
    val choices by model.choices.collectAsStateWithLifecycle()
    val close = { model.swap.value = null }
    BackHandler(onBack = close)
    ExercisePicker<Difficulty>(
        stringResource(UiR.string.swap_title, state.exercise.name), swap.query, state.exercise.difficulties(), swap.difficulty, choices, { it.label() },
        { model.swap.value = swap.copy(query = it) }, { model.swap.value = swap.copy(difficulty = it) }, onExercise, close,
    ) { UseButton(it) { model.swapFor(it) } }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutScreen(
    state: WorkoutState, files: Exercise3dFiles, model: WorkoutViewModel,
    onExercise: (String) -> Unit, onFinished: (Long) -> Unit, onClose: () -> Unit,
) {
    val session = state.session
    var finishing by rememberSaveable { mutableStateOf(false) }
    val finish = { if (session.setsLeft > 0) finishing = true else model.finish(onFinished) }
    // The keyboard needs the room.
    val typing = WindowInsets.isImeVisible
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding()) {
            TitleBar(session.name.ifBlank { stringResource(R.string.workout) }, onClose, backLabel = stringResource(R.string.session_back)) {
                Text(clock(seconds(session.startedAt)), style = MaterialTheme.typography.titleMedium)
                TextButton(finish) { Text(stringResource(R.string.finish)) }
            }
            Places(state) { place -> model.change { it.goTo(place) } }
            if (!typing) Stage(state, files)
        }
        key(session.current) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp), Arrangement.spacedBy(10.dp)) {
                Column {
                    Text(state.exercise.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                    val goal = session.exercise.goal
                    val place = if (goal.unit == Goal.Unit.Reps && !goal.eachSide) R.string.place_reps else R.string.place
                    Text(stringResource(place, session.current + 1, session.exercises.size, goal.text()), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SetTable(state, model)
                val next = session.exercise.nextSet
                if (session.exercise.goal.unit != Goal.Unit.Reps && next != null && session.timer?.work == null) {
                    val length = "${session.exercise.sets[next].amount}${session.exercise.goal.unit.short}"
                    QuietButton(stringResource(R.string.start_timer, length), model::startTimer, Modifier.fillMaxWidth())
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuietButton(stringResource(R.string.check_form), { onExercise(state.exercise.id) }, Modifier.weight(1f))
                    QuietButton(stringResource(R.string.swap_today), { model.swap.value = Swap() }, Modifier.weight(1f))
                }
            }
        }
        session.timer?.let { TimerBar(it, { model.changeTimer(it) }, { model.change { it.stopTimer() } }) }
        if (!typing) Row(Modifier.padding(horizontal = 20.dp, vertical = 10.dp).navigationBarsPadding(), Arrangement.spacedBy(8.dp)) {
            QuietButton(stringResource(R.string.add_set), { model.change { it.addSet() } }, Modifier.weight(1f))
            if (session.isLast) MainButton(stringResource(R.string.finish_workout), finish, Modifier.weight(1.4f))
            else MainButton(stringResource(R.string.next_exercise), { model.change { it.goTo(it.current + 1) } }, Modifier.weight(1.4f))
        }
    }
    if (finishing) FinishSheet(state, { model.finish(onFinished) }, { finishing = false; model.stop(); onClose() }) { finishing = false }
}

/** One bar for each exercise. Red is done, black is the one on screen. */
@Composable
private fun Places(state: WorkoutState, onPlace: (Int) -> Unit) = Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
    val colors = MaterialTheme.colorScheme
    state.session.exercises.forEachIndexed { i, item ->
        val here = i == state.session.current
        val label = stringResource(if (item.isDone) R.string.go_to_done else R.string.go_to, i + 1, state.exercises[item.exercise]?.name.orEmpty())
        Box(Modifier.weight(1f).height(48.dp).clickable { onPlace(i) }.semantics { contentDescription = label; selected = here }, Alignment.Center) {
            val color = if (item.isDone) colors.primary else if (here) colors.secondary else colors.outline
            Box(Modifier.fillMaxWidth().padding(horizontal = 2.dp).height(if (here) 10.dp else 5.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun Stage(state: WorkoutState, files: Exercise3dFiles) {
    val download by files.state.collectAsStateWithLifecycle()
    val height = with(LocalDensity.current) { (LocalWindowInfo.current.containerSize.height * 0.28f).toDp() }.coerceAtMost(260.dp)
    val size = Modifier.fillMaxWidth().height(height)
    if (download is DownloadState.Ready) ExerciseStage(state.exercise, files.folder, state.body, size)
    else ExercisePicture(state.exercise.id, size)
}

@Composable
private fun FinishSheet(state: WorkoutState, onFinish: () -> Unit, onStop: () -> Unit, onClose: () -> Unit) {
    val left = state.session.setsLeft
    val any = state.session.hasDone
    Sheet(
        stringResource(if (any) R.string.finish_title else R.string.finish_nothing_title),
        if (any) pluralStringResource(R.plurals.finish_text, left, left) else stringResource(R.string.finish_nothing), onClose,
    ) {
        if (any) MainButton(stringResource(R.string.finish_save), onFinish, Modifier.fillMaxWidth())
        if (any) QuietButton(stringResource(R.string.keep_going), onClose, Modifier.fillMaxWidth())
        else MainButton(stringResource(R.string.keep_going), onClose, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.stop_without), onStop, Modifier.fillMaxWidth())
    }
}
