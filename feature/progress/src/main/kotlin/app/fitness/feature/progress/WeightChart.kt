package app.fitness.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import app.fitness.core.model.Point
import app.fitness.core.ui.kg
import app.fitness.core.ui.short
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Weights over time. The first and the last value are written out. */
@Composable
internal fun WeightChart(points: List<Point>) {
    val (first, last) = points.first() to points.last()
    if (points.size == 1) return Text(stringResource(R.string.chart_one, last.value.kg, last.date.short), style = MaterialTheme.typography.titleMedium)
    val label = stringResource(R.string.chart_label, first.value.kg, first.date.short, last.value.kg, last.date.short)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.clearAndSetSemantics { contentDescription = label }) {
        Ends { value -> Text(stringResource(R.string.chart_kg, (if (value) last else first).value.kg), style = if (value) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.bodyLarge) }
        Canvas(Modifier.fillMaxWidth().height(110.dp).padding(vertical = 8.dp)) {
            val dot = 5.dp.toPx()
            val days = (last.date.toEpochDay() - first.date.toEpochDay()).toFloat()
            val low = points.minOf { it.value }
            val range = (points.maxOf { it.value } - low).takeIf { it > 0 }
            val spots = points.map {
                val up = range?.let { all -> ((it.value - low) / all).toFloat() } ?: 0.5f
                Offset(dot + (size.width - 2 * dot) * (it.date.toEpochDay() - first.date.toEpochDay()) / days, size.height - dot - (size.height - 2 * dot) * up)
            }
            val line = Path().apply { spots.forEachIndexed { i, spot -> if (i == 0) moveTo(spot.x, spot.y) else lineTo(spot.x, spot.y) } }
            val area = Path().apply { addPath(line); lineTo(spots.last().x, size.height); lineTo(spots.first().x, size.height); close() }
            drawPath(area, colors.surfaceVariant)
            drawPath(line, colors.primary, style = Stroke(3.dp.toPx(), join = StrokeJoin.Round))
            drawCircle(colors.primary, dot, spots.last())
        }
        Ends { end -> Text((if (end) last else first).date.short, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun Ends(text: @Composable (Boolean) -> Unit) = Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Bottom) {
    text(false)
    text(true)
}
