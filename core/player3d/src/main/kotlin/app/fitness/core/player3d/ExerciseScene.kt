package app.fitness.core.player3d

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.download.DownloadState
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.model.Body
import app.fitness.core.model.Exercise
import app.fitness.core.ui.ExercisePicture

/** The correct form at the top of a screen, in 3D or as a picture when the 3D files are not there. */
@Composable
fun ExerciseScene(exercise: Exercise, files: Exercise3dFiles, body: Body) {
    val download by files.state.collectAsStateWithLifecycle()
    val height = with(LocalDensity.current) { (LocalWindowInfo.current.containerSize.height * 0.28f).toDp() }.coerceAtMost(260.dp)
    val size = Modifier.fillMaxWidth().height(height)
    if (download is DownloadState.Ready) ExerciseStage(exercise, files.folder, body, size) else ExercisePicture(exercise.id, size)
}
