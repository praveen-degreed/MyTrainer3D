package app.fitness.core.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** A number with a minus and a plus button. [onLess] is null when it cannot go lower. */
@Composable
fun Stepper(label: String, value: String, onLess: (() -> Unit)?, onMore: () -> Unit, modifier: Modifier = Modifier) =
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        IconAction(
            R.drawable.ic_minus, stringResource(R.string.less, label), onLess ?: {}, enabled = onLess != null,
            tint = if (onLess != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
        )
        Text(value, Modifier.widthIn(min = 76.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium)
        IconAction(R.drawable.ic_plus, stringResource(R.string.more, label), onMore)
    }
