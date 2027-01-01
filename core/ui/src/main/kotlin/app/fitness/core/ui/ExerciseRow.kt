package app.fitness.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.Exercise
import coil3.compose.AsyncImage

/** A still picture of an exercise. It is inside the app, so it shows without the 3D files. */
@Composable
fun ExercisePicture(exerciseId: String, modifier: Modifier = Modifier) =
    AsyncImage("file:///android_asset/thumbs/$exerciseId.webp", contentDescription = null, modifier)

/** The main muscle, equipment and level in one line. */
@Composable
fun Exercise.summary() = listOfNotNull(
    trainedMuscles.first().name, equipment.joinToString().ifEmpty { null }, level?.name ?: stringResource(R.string.level_not_set),
).joinToString(" · ")

/** An exercise in any list. [detail] is what matters in that list: muscle and level, or sets and reps. [action] is a button at the end. */
@Composable
fun ExerciseRow(exerciseId: String, name: String, detail: String, onClick: () -> Unit, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).clickable(onClick = onClick).heightIn(min = 76.dp).padding(vertical = 8.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
            ) {
                ExercisePicture(exerciseId, Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (action == null) Icon(painterResource(R.drawable.ic_chevron_right), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            action?.invoke()
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
