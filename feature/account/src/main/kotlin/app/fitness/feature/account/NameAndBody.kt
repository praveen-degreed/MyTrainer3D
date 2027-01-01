package app.fitness.feature.account

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitness.core.data.AutoBackup
import app.fitness.core.data.BackupRepository
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.Preferences
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.google.GoogleAccount
import app.fitness.core.model.Body
import app.fitness.core.model.Profile
import app.fitness.core.player3d.ExerciseScene
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Segments
import app.fitness.core.ui.TitleBar
import app.fitness.core.ui.label
import app.fitness.core.ui.R as UiR

/** The first start: log in or not, and then the name and the body of the 3D. The app opens by itself once they are saved. */
@Composable
fun FirstStart(google: GoogleAccount, backups: BackupRepository, auto: AutoBackup, preferences: Preferences, exercises: ExerciseRepository, files: Exercise3dFiles) {
    val model = viewModel { NameAndBodyViewModel(preferences, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    var asking by rememberSaveable { mutableStateOf(!google.available) }
    var suggested by rememberSaveable { mutableStateOf("") }
    BackHandler(asking && google.available) { asking = false }
    val now = state
    when {
        now == null -> Page {}
        asking -> NameAndBody(now.copy(profile = now.profile.copy(name = now.profile.name.ifEmpty { suggested })), files, null) { model.save(it) {} }
        else -> {
            val login = viewModel { LoginViewModel(google, backups, auto) }
            Welcome(now, files, { Login(login) { suggested = it.take(Profile.MAX_NAME); asking = true } }) { asking = true }
        }
    }
}

/** Changes the name and the body of the 3D later. */
@Composable
fun NameAndBodyRoute(preferences: Preferences, exercises: ExerciseRepository, files: Exercise3dFiles, onBack: () -> Unit) {
    val model = viewModel { NameAndBodyViewModel(preferences, exercises) }
    val state by model.state.collectAsStateWithLifecycle()
    val now = state
    if (now == null) Page {} else NameAndBody(now, files, onBack) { model.save(it, onBack) }
}

@Composable
private fun Welcome(state: NameAndBodyState, files: Exercise3dFiles, login: @Composable () -> Unit, onWithout: () -> Unit) = Page {
    Example(state, files, state.profile.body, null)
    Questions {
        Text(stringResource(R.string.profile_welcome), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(R.string.login_text))
        login()
        QuietButton(stringResource(R.string.login_without), onWithout, Modifier.fillMaxWidth())
        Text(stringResource(R.string.login_private), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

/** [onBack] is null at the first start. */
@Composable
private fun NameAndBody(state: NameAndBodyState, files: Exercise3dFiles, onBack: (() -> Unit)?, onSave: (Profile) -> Unit) = Page {
    var name by rememberSaveable { mutableStateOf(state.profile.name) }
    var body by rememberSaveable { mutableStateOf(state.profile.body) }
    val focus = LocalFocusManager.current
    Example(state, files, body, onBack)
    Questions {
        if (onBack == null) Text(stringResource(R.string.profile_welcome), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        OutlinedTextField(
            name, { name = it.take(Profile.MAX_NAME) }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.profile_name)) },
            keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words, imeAction = ImeAction.Done), keyboardActions = KeyboardActions { focus.clearFocus() },
            singleLine = true, shape = RoundedCornerShape(12.dp),
        )
        Text(stringResource(R.string.profile_body), style = MaterialTheme.typography.titleMedium)
        Segments(Body.entries, body, { it.label }, { body = it })
        if (onBack == null) Text(stringResource(R.string.profile_private), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        MainButton(stringResource(if (onBack == null) R.string.profile_start else UiR.string.save), { onSave(Profile(name, body)) }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding(), content = content)

/** Shows what the chosen body looks like. */
@Composable
private fun Example(state: NameAndBodyState, files: Exercise3dFiles, body: Body, onBack: (() -> Unit)?) =
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).statusBarsPadding()) {
        if (onBack != null) TitleBar(stringResource(R.string.profile_edit), onBack)
        state.example?.let { ExerciseScene(it, files, body) }
    }

@Composable
private fun Questions(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp).navigationBarsPadding(), Arrangement.spacedBy(12.dp), content = content)
