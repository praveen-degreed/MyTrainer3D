package app.fitness.core.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.fitness.core.model.EditScope
import java.time.DayOfWeek
import java.time.LocalDate

/** Asks which weeks an edit is for. */
@Composable
fun ScopeSheet(thisWeek: Boolean, onScope: (EditScope) -> Unit, onClose: () -> Unit) =
    Sheet(stringResource(R.string.scope_title), stringResource(R.string.scope_text), onClose) {
        MainButton(stringResource(if (thisWeek) R.string.scope_this else R.string.scope_that), { onScope(EditScope.OnlyThisWeek) }, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.scope_all), { onScope(EditScope.AllFutureWeeks) }, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.keep_editing), onClose, Modifier.fillMaxWidth())
    }

/** One day to choose. It cannot be chosen when [onClick] is null. */
@Composable
fun DayChoice(day: DayOfWeek, detail: String, onClick: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().clickable(onClick != null) { onClick?.invoke() }.heightIn(min = 56.dp).padding(vertical = 8.dp)) {
        Text(day.fullName, style = MaterialTheme.typography.titleMedium)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

/** Asks for another day than [except]. [detail] tells what is on a day now. */
@Composable
fun OtherDaySheet(title: String, text: String, except: DayOfWeek, detail: @Composable (DayOfWeek) -> String, onDay: (DayOfWeek) -> Unit, onClose: () -> Unit) =
    Sheet(title, text, onClose) {
        Column { for (day in DayOfWeek.entries) if (day != except) DayChoice(day, detail(day)) { onDay(day) } }
    }

/** The frame around a day that is being edited. Nothing is kept before [onSave], and closing asks first. */
@Composable
fun DayEditor(date: LocalDate, edited: Boolean, onSave: () -> Unit, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    var leaving by rememberSaveable { mutableStateOf(false) }
    val close = { if (edited) leaving = true else onClose() }
    BackHandler(edited) { close() }
    TitleBar(date.long, close, icon = R.drawable.ic_close, backLabel = stringResource(R.string.day_close)) {
        TextButton(onSave, enabled = edited) { Text(stringResource(R.string.save)) }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(10.dp), content = content)
    if (leaving) Sheet(stringResource(R.string.leave_title), stringResource(R.string.leave_text), { leaving = false }) {
        MainButton(stringResource(R.string.keep_editing), { leaving = false }, Modifier.fillMaxWidth())
        QuietButton(stringResource(R.string.leave), onClose, Modifier.fillMaxWidth())
    }
}
