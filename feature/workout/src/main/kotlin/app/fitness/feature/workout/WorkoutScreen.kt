package app.fitness.feature.workout

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.model.Difficulty
import app.fitness.core.model.difficulties
import app.fitness.core.player3d.ExerciseScene
import app.fitness.core.ui.ExercisePicker
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.UseButton
import app.fitness.core.ui.label
import app.fitness.core.ui.text
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** [onFinished] gets the key of the saved workout. [onPick] adds an exercise to a free workout. */
@Composable
fun WorkoutRoute(
    workouts: WorkoutRepository, exercises: ExerciseRepository, preferences: Preferences, files: Exercise3dFiles,
    onExercise: (String) -> Unit, onFinished: (Long) -> Unit, onPick: () -> Unit, onClose: () -> Unit,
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
        if (open != null) SwapScreen(now, open, model, onExercise) else WorkoutScreen(now, files, model, onExercise, onFinished, onPick, onClose)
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

/** What is open on top of the workout. */
private enum class Open { Nothing, Menu, Finish }

/** One set at a time. Everything else is behind the three dots. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutScreen(
    state: WorkoutState, files: Exercise3dFiles, model: WorkoutViewModel,
    onExercise: (String) -> Unit, onFinished: (Long) -> Unit, onPick: () -> Unit, onClose: () -> Unit,
) {
    val session = state.session
    val timer = session.timer
    val over = session.setsLeft == 0
    if (over && !session.free) return LaunchedEffect(Unit) { model.finish(onFinished) }
    if (over) return OneMoreScreen(state.trained, onPick) { model.finish(onFinished) }
    if (timer != null && timer.work == null) return RestScreen(state, timer, { model.changeTimer(15) }) { model.change { it.stopTimer() } }

    var open by rememberSaveable { mutableStateOf(Open.Nothing) }
    val none = { open = Open.Nothing }
    // The keyboard needs the room.
    val typing = WindowInsets.isImeVisible
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding()) {
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconAction(UiR.drawable.ic_back, stringResource(R.string.session_back), onClose)
                Places(state, Modifier.weight(1f)) { place -> model.change { it.goTo(place).stopTimer() } }
                IconAction(UiR.drawable.ic_more, stringResource(R.string.menu), { open = Open.Menu })
            }
            if (!typing) ExerciseScene(state.exercise, files, state.body)
        }
        key(session.current) { OneSet(state, model, Modifier.weight(1f)) }
        if (!typing) SetButtons(state, model)
    }
    when (open) {
        Open.Nothing -> Unit
        Open.Menu -> MenuSheet(
            state, { none(); onExercise(state.exercise.id) }, { none(); model.swap.value = Swap() }, { none(); model.change { it.addSet() } },
            { none(); model.undo() }, { open = Open.Finish }, none,
        )
        Open.Finish -> FinishSheet(state, { model.finish(onFinished) }, { none(); model.stop(); onClose() }, none)
    }
}

/** One bar for each exercise. Red is done, black is the one on screen. A tap goes to one that is not done. */
@Composable
private fun Places(state: WorkoutState, modifier: Modifier, onPlace: (Int) -> Unit) = Row(modifier) {
    val colors = MaterialTheme.colorScheme
    state.session.exercises.forEachIndexed { i, item ->
        val here = i == state.session.current
        val label = stringResource(if (item.isDone) R.string.go_to_done else R.string.go_to, i + 1, state.exercises[item.exercise]?.name.orEmpty())
        Box(
            Modifier.weight(1f).height(48.dp).clickable(!item.isDone && !here) { onPlace(i) }.semantics { contentDescription = label; selected = here },
            Alignment.Center,
        ) {
            val color = if (item.isDone) colors.primary else if (here) colors.secondary else colors.outline
            Box(Modifier.fillMaxWidth().padding(horizontal = 3.dp).height(8.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun MenuSheet(
    state: WorkoutState, onForm: () -> Unit, onSwap: () -> Unit, onAddSet: () -> Unit, onUndo: () -> Unit, onFinish: () -> Unit, onClose: () -> Unit,
) = Sheet(state.exercise.name, null, onClose) {
    Column {
        MenuItem(R.string.check_form, onForm)
        MenuItem(R.string.swap_today, onSwap)
        MenuItem(R.string.add_set, onAddSet)
        if (state.session.lastSet != null) MenuItem(R.string.undo_set, onUndo)
        MenuItem(R.string.finish_now, onFinish)
    }
    QuietButton(stringResource(R.string.keep_going), onClose, Modifier.fillMaxWidth())
}

@Composable
private fun MenuItem(text: Int, onClick: () -> Unit) = Column {
    Box(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 56.dp), Alignment.CenterStart) {
        Text(stringResource(text), style = MaterialTheme.typography.titleMedium)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
