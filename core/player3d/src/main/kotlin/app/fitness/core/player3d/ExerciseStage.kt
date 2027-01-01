package app.fitness.core.player3d

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import app.fitness.core.model.Body
import app.fitness.core.model.Exercise
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExercisePlayer
import app.talktofit.exerciseplayer.ExerciseSex
import app.talktofit.exerciseplayer.ExerciseTheme
import java.io.File
import app.talktofit.exerciseplayer.Exercise as PlayerExercise

/**
 * The exercise in 3D: drag turns it, a pinch zooms. With a [mistake] it shows the wrong form and looks at that part of the body.
 * [files] is the folder with the 3D files, or null when they are inside the app.
 * [onShown] is called for every drawn frame, so the first call means the exercise is on screen.
 */
@Composable
fun ExerciseStage(
    exercise: Exercise,
    files: File?,
    body: Body,
    playing: Boolean,
    speed: Float,
    mistake: Exercise.Mistake?,
    accent: Color,
    onShown: () -> Unit,
    onError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val assets = LocalContext.current.applicationContext.assets
    ExercisePlayer(
        exercise = remember(exercise) { exercise.forPlayer() },
        library = remember(files) { if (files == null) ExerciseLibrary(assets, "3d") else ExerciseLibrary(files) },
        modifier = modifier,
        sex = if (body == Body.Male) ExerciseSex.MALE else ExerciseSex.FEMALE,
        playing = playing,
        speed = speed,
        mistake = remember(mistake) { mistake?.forPlayer() },
        theme = ExerciseTheme.SILVER,
        accent = accent,
        onFrame = { onShown() },
        onError = { onError() },
    )
}

private fun Exercise.forPlayer() =
    PlayerExercise(id, name, frames, fps, muscles.map { PlayerExercise.Muscle(it.name, it.share) }, mistakes.map { it.forPlayer() })

private fun Exercise.Mistake.forPlayer() = PlayerExercise.Mistake(id, region, label)
