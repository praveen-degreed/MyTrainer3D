package app.fitness.feature.about

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.BackupRepository
import app.fitness.core.model.Backup
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.long
import java.time.LocalDate
import app.fitness.core.ui.R as UiR

@Composable
internal fun BackupSection(backups: BackupRepository) {
    val model = viewModel { BackupViewModel(backups) }
    val state by model.state.collectAsStateWithLifecycle()
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { if (it != null) model.save(it) }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { if (it != null) model.open(it) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.backup_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.backup_text))
        val result = when (state) {
            BackupState.Saved -> R.string.backup_saved
            BackupState.NotSaved -> R.string.backup_not_saved
            BackupState.Loaded -> R.string.backup_loaded
            BackupState.NotLoaded -> R.string.backup_not_loaded
            BackupState.NotABackup -> R.string.backup_other_file
            BackupState.TooNew -> R.string.backup_too_new
            BackupState.Unreadable -> R.string.backup_unreadable
            BackupState.Idle, is BackupState.Asking -> null
        }
        if (result != null) Text(stringResource(result), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleMedium)
        QuietButton(stringResource(R.string.backup_save), { save.launch("${Backup.APP}-backup-${LocalDate.now()}.json") }, Modifier.fillMaxWidth())
        // Some phones do not know the type of the file, so all files can be chosen.
        QuietButton(stringResource(R.string.backup_load), { open.launch(arrayOf("*/*")) }, Modifier.fillMaxWidth())
    }
    (state as? BackupState.Asking)?.let { LoadSheet(it.backup, model::load, model::cancel) }
}

@Composable
private fun LoadSheet(backup: Backup, onLoad: () -> Unit, onClose: () -> Unit) {
    val workouts = backup.history.workouts.size
    val days = backup.diary.size
    val date = LocalDate.ofEpochDay(backup.day)
    Sheet(stringResource(R.string.backup_ask, date.long, date.year), stringResource(R.string.backup_ask_text), onClose) {
        val inside = listOf(pluralStringResource(R.plurals.backup_workouts, workouts, workouts), pluralStringResource(R.plurals.backup_days, days, days))
        Text(inside.joinToString(" · "), style = MaterialTheme.typography.titleMedium)
        MainButton(stringResource(R.string.backup_replace), onLoad, Modifier.fillMaxWidth())
        QuietButton(stringResource(UiR.string.not_now), onClose, Modifier.fillMaxWidth())
    }
}
