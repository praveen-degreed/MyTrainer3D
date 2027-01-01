package app.fitness

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import app.fitness.core.ui.R as UiR

/** Play installs the new versions, so this one only tells its version. Same shape as [Updates] of the versions from GitHub. */
@Suppress("UNUSED_PARAMETER")
class Updates(context: Context, scope: CoroutineScope, small: Boolean) {
    private val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

    fun checkDaily() = Unit

    @Composable
    fun Notice() = Unit

    @Composable
    fun Version() = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(UiR.string.version_title, version), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.version_play))
    }
}
