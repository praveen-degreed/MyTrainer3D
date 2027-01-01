package app.fitness.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp

/** The first letter of the name in a circle. Only decoration for a screen reader. */
@Composable
fun Avatar(name: String, size: Dp, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.size(size).clip(CircleShape).background(colors.secondary).clearAndSetSemantics {}, Alignment.Center) {
        // The circle does not grow with the text size of the phone, so the letter does not either.
        if (name.isEmpty()) Icon(painterResource(R.drawable.ic_person), null, Modifier.size(size * 0.6f), tint = colors.onSecondary)
        else Text(name.substring(0, name.offsetByCodePoints(0, 1)).uppercase(), color = colors.onSecondary, fontSize = with(LocalDensity.current) { (size * 0.5f).toSp() }, style = MaterialTheme.typography.headlineMedium)
    }
}
