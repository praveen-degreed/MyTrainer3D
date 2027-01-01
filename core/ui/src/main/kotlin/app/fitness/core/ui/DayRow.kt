package app.fitness.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

/** One day in a week plan. [changed] tells that it differs in this week only. [quiet] is for a day with nothing planned. */
@Composable
fun DayRow(
    date: LocalDate, today: Boolean, title: String, detail: String, onClick: () -> Unit,
    changed: Boolean = false, quiet: Boolean = false, end: @Composable RowScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val ink = if (today) colors.primary else colors.onSurface
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 76.dp).padding(vertical = 8.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
    ) {
        // Grows with the text size, so the names stay in line.
        Column(Modifier.width(with(LocalDensity.current) { 44.sp.toDp() }), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(date.dayOfWeek.shortName, softWrap = false, overflow = TextOverflow.Visible, color = ink, style = MaterialTheme.typography.labelLarge)
            Text("${date.dayOfMonth}", color = ink, style = MaterialTheme.typography.headlineMedium)
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = if (quiet) colors.onSurfaceVariant else colors.onSurface)
            val facts = listOfNotNull(detail, if (today) stringResource(R.string.today) else null, if (changed) stringResource(R.string.changed) else null)
            Text(facts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        end()
    }
    HorizontalDivider(color = colors.outlineVariant)
}
