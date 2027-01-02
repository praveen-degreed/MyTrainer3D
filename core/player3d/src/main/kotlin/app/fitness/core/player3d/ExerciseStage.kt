package app.fitness.core.player3d

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import app.fitness.core.model.Body
import app.fitness.core.model.Exercise
import app.fitness.core.ui.ExercisePicture
import app.fitness.core.ui.IconAction
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExercisePlayerView
import app.talktofit.exerciseplayer.ExerciseSex
import app.talktofit.exerciseplayer.ExerciseTheme
import java.io.File
import app.talktofit.exerciseplayer.Exercise as PlayerExercise

/**
 * The exercise in 3D: drag turns it, a pinch zooms. With a [mistake] it shows the wrong form and looks at that part of the body.
 * After that a button puts it back; [buttonModifier] keeps the button off the edges of a full screen.
 * [files] is the folder with the 3D files, or null when they are inside the app. A still picture shows until the 3D is there.
 */
@Composable
fun ExerciseStage(
    exercise: Exercise, files: File?, body: Body, modifier: Modifier = Modifier,
    playing: Boolean = true, speed: Float = 1f, mistake: Exercise.Mistake? = null, buttonModifier: Modifier = Modifier,
) = Box(modifier, Alignment.Center) {
    val assets = LocalContext.current.applicationContext.assets
    var failed by remember(exercise, body) { mutableStateOf(false) }
    var shown by remember(exercise) { mutableStateOf(false) }
    var moved by remember(exercise, body) { mutableStateOf(false) }
    var resets by remember { mutableIntStateOf(0) }
    if (failed) {
        Text(stringResource(R.string.stage_error), Modifier.padding(20.dp), textAlign = TextAlign.Center)
        return@Box
    }
    val library = remember(files) { if (files == null) ExerciseLibrary(assets, "3d") else ExerciseLibrary(files) }
    val accent = MaterialTheme.colorScheme.primary.toArgb()
    var player by remember { mutableStateOf<ExercisePlayerView?>(null) }
    AndroidView(
        { context -> ExercisePlayerView(context).apply { theme = ExerciseTheme.SILVER }.also { player = it } },
        Modifier.fillMaxSize().onMove { moved = true },
    ) { view ->
        view.onFrame = { shown = true }
        view.onError = { failed = true }
        view.accent = accent
        view.playing = playing
        view.speed = speed
    }
    LaunchedEffect(player, mistake) { player?.compare(mistake?.forPlayer()) }
    // The player has no other way to put the camera back than to load the exercise again.
    LaunchedEffect(player, exercise, body, library, resets) {
        player?.load(exercise.forPlayer(), if (body == Body.Male) ExerciseSex.MALE else ExerciseSex.FEMALE, library)
    }
    if (!shown) ExercisePicture(exercise.id, Modifier.fillMaxSize())
    if (moved) IconAction(
        R.drawable.ic_reset_view, stringResource(R.string.reset_view),
        {
            moved = false
            resets++
        },
        Modifier.align(Alignment.TopStart).then(buttonModifier).padding(8.dp),
    )
}

/** Only watches the fingers. The player below still gets every touch. */
private fun Modifier.onMove(moved: () -> Unit) = pointerInput(Unit) {
    awaitEachGesture {
        val start = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        do {
            val fingers = awaitPointerEvent(PointerEventPass.Initial).changes
            if (fingers.size > 1 || (fingers.first().position - start.position).getDistance() > viewConfiguration.touchSlop) moved()
        } while (fingers.any { it.pressed })
    }
}

private fun Exercise.forPlayer() =
    PlayerExercise(id, name, frames, fps, muscles.map { PlayerExercise.Muscle(it.name, it.share) }, mistakes.map { it.forPlayer() })

private fun Exercise.Mistake.forPlayer() = PlayerExercise.Mistake(id, region, label)
