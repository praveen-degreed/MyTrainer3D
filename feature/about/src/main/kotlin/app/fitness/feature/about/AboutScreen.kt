package app.fitness.feature.about

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.fitness.core.ui.IconAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import app.fitness.core.ui.R as UiR

private const val PRIVACY_POLICY = "https://praveen-degreed.github.io/MyTrainer3D/privacy.html"

/** [licence] is a file in `third_party/assets/licences`. Null when the text above links to it. */
private enum class Credit(@param:StringRes val title: Int, @param:StringRes val text: Int, val licence: String?) {
    Player(R.string.credit_player, R.string.credit_player_text, "exercise-player.txt"),
    Gym3d(R.string.credit_gym3d, R.string.credit_gym3d_text, "gym3d.txt"),
    MoveKit(R.string.credit_movekit, R.string.credit_movekit_text, null),
    Barlow(R.string.credit_barlow, R.string.credit_barlow_text, "barlow.txt"),
    Libraries(R.string.credit_libraries, R.string.credit_libraries_text, "apache-2.0.txt"),
    Play(R.string.credit_play, R.string.credit_play_text, null),
}

@Composable
fun AboutRoute(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        IconAction(UiR.drawable.ic_back, stringResource(UiR.string.back), onBack, Modifier.padding(horizontal = 8.dp))
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding()) {
            Text(stringResource(R.string.about_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.about_independent), Modifier.padding(top = 8.dp))
            Heading(R.string.about_health_title)
            Text(stringResource(R.string.about_health))
            Heading(R.string.about_privacy_title)
            Text(stringResource(R.string.about_privacy))
            val browser = LocalUriHandler.current
            // Without a browser there is nothing to open.
            TextButton({ runCatching { browser.openUri(PRIVACY_POLICY) } }) { Text(stringResource(R.string.about_privacy_open)) }
            Heading(R.string.about_credits)
            for (credit in Credit.entries) CreditItem(credit)
        }
    }
}

@Composable
private fun Heading(@StringRes text: Int) =
    Text(stringResource(text), Modifier.padding(top = 24.dp, bottom = 4.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)

@Composable
private fun CreditItem(credit: Credit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Text(stringResource(credit.title), Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(credit.text), style = MaterialTheme.typography.bodyMedium)
    if (credit.licence == null) return
    TextButton({ open = !open }) { Text(stringResource(if (open) R.string.about_hide_licence else R.string.about_read_licence)) }
    if (open) Text(licenceText(credit.licence), Modifier.padding(bottom = 12.dp), style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun licenceText(file: String): String {
    val assets = LocalContext.current.assets
    val text by produceState("", file) {
        value = withContext(Dispatchers.IO) { assets.open("licences/$file").use { it.readBytes() }.decodeToString() }
    }
    return text
}
