package app.fitness.core.player3d

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.fitness.core.model.Body
import app.fitness.core.model.Exercise
import app.fitness.core.ui.ExercisePicture
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExercisePlayer
import app.talktofit.exerciseplayer.ExerciseSex
import app.talktofit.exerciseplayer.ExerciseTheme
import java.io.File
import app.talktofit.exerciseplayer.Exercise as PlayerExercise

/**
 * The exercise in 3D: drag turns it, a pinch zooms. With a [mistake] it shows the wrong form and looks at that part of the body.
 * [files] is the folder with the 3D files, or null when they are inside the app. A still picture shows until the 3D is there.
 */
@Composable
fun ExerciseStage(
    exercise: Exercise, files: File?, body: Body, modifier: Modifier = Modifier,
    playing: Boolean = true, speed: Float = 1f, mistake: Exercise.Mistake? = null,
) = Box(modifier, Alignment.Center) {
    val assets = LocalContext.current.applicationContext.assets
    var failed by remember(exercise, body) { mutableStateOf(false) }
    var shown by remember(exercise) { mutableStateOf(false) }
    if (failed) Text(stringResource(R.string.stage_error), Modifier.padding(20.dp), textAlign = TextAlign.Center)
    else ExercisePlayer(
        exercise = remember(exercise) { exercise.forPlayer() },
        library = remember(files) { if (files == null) ExerciseLibrary(assets, "3d") else ExerciseLibrary(files) },
        modifier = Modifier.fillMaxSize(),
        sex = if (body == Body.Male) ExerciseSex.MALE else ExerciseSex.FEMALE,
        playing = playing,
        speed = speed,
        mistake = remember(mistake) { mistake?.forPlayer() },
        theme = ExerciseTheme.SILVER,
        accent = MaterialTheme.colorScheme.primary,
        onFrame = { shown = true },
        onError = { failed = true },
    )
    if (!failed && !shown) ExercisePicture(exercise.id, Modifier.fillMaxSize())
}

private fun Exercise.forPlayer() =
    PlayerExercise(id, name, frames, fps, muscles.map { PlayerExercise.Muscle(it.name, it.share) }, mistakes.map { it.forPlayer() })

private fun Exercise.Mistake.forPlayer() = PlayerExercise.Mistake(id, region, label)
