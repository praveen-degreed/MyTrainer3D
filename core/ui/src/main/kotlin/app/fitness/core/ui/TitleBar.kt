package app.fitness.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** The top of a screen that was opened from another one. */
@Composable
fun TitleBar(
    title: String, onBack: () -> Unit, modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.ic_back, backLabel: String = stringResource(R.string.back), actions: @Composable RowScope.() -> Unit = {},
) = Row(modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
    IconAction(icon, backLabel, onBack)
    Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
    actions()
}
