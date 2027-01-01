package app.fitness

import android.content.Context
import androidx.compose.runtime.Composable
import app.fitness.core.download.AppUpdates
import app.fitness.feature.update.UpdateCard
import app.fitness.feature.update.VersionInfo
import kotlinx.coroutines.CoroutineScope

/** The versions from GitHub look for a new one there. The Play version has its own [Updates]. */
class Updates(context: Context, scope: CoroutineScope, small: Boolean) {
    private val updates = AppUpdates(context, scope, small)

    fun checkDaily() = updates.checkDaily()

    /** On the start screen, when there is something new. */
    @Composable
    fun Notice() = UpdateCard(updates)

    @Composable
    fun Version() = VersionInfo(updates)
}
