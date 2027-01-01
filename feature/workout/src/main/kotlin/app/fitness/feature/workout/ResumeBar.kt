package app.fitness.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.ui.R as UiR

/** Leads back to the workout that is going on. Nothing when there is none. */
@Composable
fun ResumeBar(workouts: WorkoutRepository, onContinue: () -> Unit) {
    val session by workouts.session.collectAsStateWithLifecycle(null)
    val name = session?.name ?: return
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().background(colors.secondary).clickable(onClick = onContinue).heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.resume, name.ifBlank { stringResource(UiR.string.workout) }), Modifier.weight(1f), colors.onSecondary)
        Text(stringResource(R.string.resume_continue), Modifier.padding(start = 12.dp), colors.onSecondary, style = MaterialTheme.typography.labelLarge)
    }
}
