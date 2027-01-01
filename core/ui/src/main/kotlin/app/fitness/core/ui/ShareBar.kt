package app.fitness.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** A label with a bar from 0 to 1. [value] is shown after the bar when the number matters. */
@Composable
fun ShareBar(label: String, share: Float, modifier: Modifier = Modifier, value: String? = null) {
    val bar = RoundedCornerShape(3.dp)
    Row(
        modifier.fillMaxWidth().heightIn(min = 32.dp).clearAndSetSemantics { contentDescription = "$label ${value ?: "${(share * 100).toInt()}%"}" },
        Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
    ) {
        Text(label, Modifier.width(112.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)), style = MaterialTheme.typography.bodyLarge)
        Box(Modifier.weight(1f).height(12.dp).clip(bar).background(MaterialTheme.colorScheme.surfaceVariant)) {
            Box(Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).height(12.dp).background(MaterialTheme.colorScheme.primary))
        }
        if (value != null) Text(value, Modifier.widthIn(min = 32.dp), textAlign = TextAlign.End, style = MaterialTheme.typography.headlineMedium)
    }
}
