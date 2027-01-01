package app.fitness.feature.plan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.fitness.core.model.EditScope
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.QuietButton
import app.fitness.core.ui.Sheet
import app.fitness.core.ui.fullName
import java.time.DayOfWeek

/** Asks which weeks an edit is for. */
@Composable
internal fun ScopeSheet(thisWeek: Boolean, onScope: (EditScope) -> Unit, onClose: () -> Unit) =
    Sheet(stringResource(R.string.scope_title), stringResource(R.string.scope_text), onClose) {
        MainButton(stringResource(if (thisWeek) R.string.scope_this else R.string.scope_that), { onScope(EditScope.OnlyThisWeek) }, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.scope_all), { onScope(EditScope.AllFutureWeeks) }, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.keep_editing), onClose, Modifier.fillMaxWidth())
    }

/** One day to choose. It cannot be chosen when [onClick] is null. */
@Composable
internal fun DayChoice(day: DayOfWeek, detail: String, onClick: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().clickable(onClick != null) { onClick?.invoke() }.heightIn(min = 56.dp).padding(vertical = 8.dp)) {
        Text(day.fullName, style = MaterialTheme.typography.titleMedium)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
