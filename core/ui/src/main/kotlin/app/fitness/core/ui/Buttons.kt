package app.fitness.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

private val Corner = RoundedCornerShape(12.dp)

@Composable
fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Button(onClick, modifier.heightIn(min = 50.dp), enabled, shape = Corner) { Text(text, textAlign = TextAlign.Center) }

@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    OutlinedButton(onClick, modifier.heightIn(min = 48.dp), shape = Corner, border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)) {
        Text(text, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
    }

/** A small choice below the big button. */
@Composable
fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    TextButton(onClick, modifier.heightIn(min = 48.dp)) {
        Text(text, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, textDecoration = TextDecoration.Underline)
    }

@Composable
fun IconAction(@DrawableRes icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.onSurface, enabled: Boolean = true) =
    IconButton(onClick, modifier, enabled) { Icon(painterResource(icon), label, tint = tint) }

/** One choice in a row of choices. */
@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.heightIn(min = 48.dp).clip(CircleShape).background(if (selected) colors.secondary else colors.surfaceVariant)
            .selectable(selected, role = Role.RadioButton, onClick = onClick).padding(horizontal = 16.dp),
        Alignment.Center,
    ) { Text(text, color = if (selected) colors.onSecondary else colors.onSurface, style = MaterialTheme.typography.labelLarge) }
}

/** Two or three choices that share one bar. [selectedColor] tells a warning choice apart from a normal one. */
@Composable
fun <T> Segments(
    options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier,
    selectedColor: Color = MaterialTheme.colorScheme.secondary,
) {
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Min).background(MaterialTheme.colorScheme.surfaceVariant, Corner).padding(4.dp).selectableGroup(),
        Arrangement.spacedBy(4.dp),
    ) {
        for (option in options) {
            val on = option == selected
            Box(
                Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp).clip(RoundedCornerShape(9.dp))
                    .background(if (on) selectedColor else Color.Transparent)
                    .selectable(on, role = Role.RadioButton) { onSelect(option) }.padding(horizontal = 8.dp),
                Alignment.Center,
            ) {
                Text(
                    label(option), color = if (on) Color.White else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                )
            }
        }
    }
}
