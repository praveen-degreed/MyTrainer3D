package app.fitness.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val Corner = RoundedCornerShape(10.dp)

/** A big box to tick. [label] says what it ticks. */
@Composable
fun Tick(done: Boolean, label: String, enabled: Boolean = true, onTick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    Box(
        Modifier.size(48.dp).clip(Corner).background(if (done) colors.primary else colors.surface).border(2.dp, if (done) colors.primary else colors.outline, Corner)
            .toggleable(done, enabled, Role.Checkbox) { focus.clearFocus(); onTick() }.semantics { contentDescription = label },
        Alignment.Center,
    ) { Icon(painterResource(R.drawable.ic_check), null, tint = if (done) colors.onPrimary else if (enabled) colors.onSurface else colors.outline) }
}
