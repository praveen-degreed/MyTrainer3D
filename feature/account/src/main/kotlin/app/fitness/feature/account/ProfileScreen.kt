package app.fitness.feature.account

import android.os.CancellationSignal
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.AutoBackup
import app.fitness.core.data.BackupRepository
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.google.GoogleAccount
import app.fitness.core.model.Tracker
import app.fitness.core.ui.Avatar
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.LinkRow
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.amount
import app.fitness.core.ui.greeting
import app.fitness.core.ui.kg
import app.fitness.core.ui.label
import app.fitness.core.ui.lastSaved
import app.fitness.core.ui.long
import app.fitness.core.ui.title
import app.fitness.core.ui.R as UiR

/** All of today in one look, and what the user chose. [meal] is the next meal and [diet] the diet chart. */
@Composable
fun ProfileRoute(
    plans: PlanRepository, workouts: WorkoutRepository, diary: DiaryRepository, preferences: Preferences, auto: AutoBackup, backups: BackupRepository, google: GoogleAccount,
    onBack: () -> Unit, onWorkout: () -> Unit, onPlans: () -> Unit, onEdit: () -> Unit, onSettings: () -> Unit, meal: @Composable () -> Unit, diet: @Composable () -> Unit,
) {
    val model = viewModel { ProfileViewModel(plans, workouts, diary, preferences, auto) }
    val loaded by model.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val state = loaded ?: return@Column
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding()) {
            TitleBar(stringResource(UiR.string.profile), onBack) { IconAction(UiR.drawable.ic_settings, stringResource(UiR.string.settings), onSettings) }
        }
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 18.dp),
                Arrangement.spacedBy(14.dp), Alignment.CenterVertically,
            ) {
                Avatar(state.profile.name, 60.dp)
                Column {
                    Text(state.part.greeting(state.profile.name), style = MaterialTheme.typography.headlineLarge)
                    Text(state.date.long, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Title(stringResource(UiR.string.today))
                Workout(state, { model.start(onWorkout) }, onWorkout)
                Line()
                meal()
                Tiles(state)
                Title(stringResource(R.string.my_plans), Modifier.padding(top = 22.dp))
                val count = state.workouts
                LinkRow(stringResource(R.string.my_workouts), if (count == 0) stringResource(R.string.my_plan_none) else pluralStringResource(R.plurals.workouts_this_week, count, count), onPlans)
                Line()
                diet()
                Line()
                LinkRow(stringResource(R.string.profile_edit), listOf(state.profile.name, state.profile.body.label).filter { it.isNotEmpty() }.joinToString(" · "), onEdit)
                Line()
                Lock(state.lock, model::lock)
                Title(stringResource(R.string.my_backup), Modifier.padding(top = 22.dp))
                Backup(state, google.available, onSettings)
                if (google.available && (!state.backup.inCloud || state.backup.failed)) Login(viewModel { LoginViewModel(google, backups, auto) }, model::suggest)
            }
        }
    }
}

@Composable
private fun Title(text: String, modifier: Modifier = Modifier) = Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)

@Composable
private fun Line() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

@Composable
private fun Workout(state: ProfileState, onStart: () -> Unit, onContinue: () -> Unit) =
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        val workout = state.workout
        Column(Modifier.weight(1f)) {
            // Without any workout this week there is nothing to rest from.
            val title = if (!workout.isRest) workout.title() else stringResource(if (state.workouts == 0) UiR.string.workout else UiR.string.rest_day)
            Text(title, style = MaterialTheme.typography.titleMedium)
            val hint = if (state.done) stringResource(R.string.finished_today) else if (workout.isRest) stringResource(R.string.nothing_planned) else workout.amount()
            Text(hint, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        if (state.training) MainButton(stringResource(R.string.continue_short), onContinue)
        else if (!workout.isRest && !state.done) MainButton(stringResource(R.string.start_short), onStart)
    }

/** What is written down today. The trackers themselves are on Today. */
@Composable
private fun Tiles(state: ProfileState) = FlowRow(Modifier.fillMaxWidth().padding(top = 12.dp), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
    val tile = Modifier.weight(1f)
    if (Tracker.Water in state.trackers) Tile(stringResource(R.string.tile_water), "${state.log.water}", stringResource(R.string.tile_glasses), tile)
    Tile(stringResource(R.string.tile_active), "${state.minutes}", stringResource(R.string.tile_minutes), tile)
    if (Tracker.Sleep in state.trackers) Tile(stringResource(R.string.tile_sleep), state.log.sleep.kg, stringResource(R.string.tile_hours), tile)
    state.weight?.let { Tile(stringResource(R.string.tile_weight), it.value.kg, stringResource(UiR.string.kg), tile) }
}

@Composable
private fun Tile(name: String, value: String, unit: String, modifier: Modifier) =
    Column(modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 10.dp).semantics(mergeDescendants = true) {}) {
        Text(name, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.headlineMedium)
        Text(unit, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }

/** The finger is asked before it is turned on, so nobody locks themselves out. */
@Composable
private fun Lock(on: Boolean, onChange: (Boolean) -> Unit) {
    val activity = LocalActivity.current ?: return
    var missing by remember { mutableStateOf(false) }
    fun change(new: Boolean) {
        missing = new && !activity.canLock()
        if (!new) onChange(false) else if (!missing) activity.askFinger(CancellationSignal()) { onChange(true) }
    }
    Row(
        Modifier.fillMaxWidth().toggleable(on, role = Role.Switch, onValueChange = ::change).heightIn(min = 64.dp).padding(vertical = 8.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.lock_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(if (missing) R.string.lock_none else R.string.lock_hint), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(on, null, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.secondary))
    }
}

@Composable
private fun Backup(state: ProfileState, login: Boolean, onSettings: () -> Unit) {
    val backup = state.backup
    val title = if (backup.file == null) R.string.my_backup_off else if (backup.failed) R.string.my_backup_failed else R.string.my_backup_on
    val savedAt = backup.savedAt
    val hint = when {
        backup.file == null -> stringResource(R.string.my_backup_off_hint)
        backup.failed -> stringResource(R.string.my_backup_failed_hint)
        savedAt == null -> stringResource(R.string.my_backup_soon)
        else -> lastSaved(savedAt)
    }
    // With a login below it, the button does the work.
    if (backup.file != null || !login) LinkRow(stringResource(title), hint, onSettings)
    else Text(hint, Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
}
