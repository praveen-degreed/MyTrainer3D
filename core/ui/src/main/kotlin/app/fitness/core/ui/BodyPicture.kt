package app.fitness.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import app.fitness.core.model.MuscleGroup

/** The front and the back of a body, side by side. The groups in [trained] are red. It is our own drawing. */
@Composable
fun BodyPicture(trained: Set<MuscleGroup>, size: Dp, modifier: Modifier = Modifier) {
    val names = trained.sorted().joinToString { it.name }
    val label = if (names.isEmpty()) stringResource(R.string.body_none) else stringResource(R.string.body_trained, names)
    val red = MaterialTheme.colorScheme.primary
    val color = { group: MuscleGroup -> if (group in trained) red else Resting }
    Canvas(modifier.size(size).semantics { contentDescription = label; role = Role.Image }) {
        scale(this.size.width / WIDTH, pivot = Offset.Zero) {
            figure(color, front = true)
            translate(FIGURE + GAP) { figure(color, front = false) }
        }
    }
}

private const val FIGURE = 100f
private const val GAP = 4f
private const val WIDTH = 2 * FIGURE + GAP

private val Resting = Color(0xFFB9C1CB)
private val Plain = Color(0xFFD3D8DF)

// The left half of each shape. The right half is its mirror.
private val Chest = shape("M49 35C42 32 36 34 35 40C34 50 40 56 49 54Z")
private val Side = shape("M36 57L44 58L44 92L38 90C35 78 34 68 36 57Z")
private val Abs = shape("M46 58H50V96Q48 96 46 94Z")
private val Obliques = shape("M45.5 58H37.5C37 70 38 82 40 91L45.5 94Z")
private val Hips = shape("M37 94L49 99V106L44 107L34 103Z")
private val Back = shape("M49 33C42 32 36 34 35 41C34 56 39 70 49 90Z")
private val Waist = shape("M35.5 60C36 72 39 82 48 92L37 93C35 82 34 72 35.5 60Z")

private fun shape(path: String) = PathParser().parsePathString(path).toPath()

private fun DrawScope.figure(color: (MuscleGroup) -> Color, front: Boolean) {
    ellipse(50f, 14f, 9f, 11f, Plain)
    drawRect(Plain, Offset(45f, 22f), Size(10f, 11f))
    half(color, front)
    scale(-1f, 1f, Offset(FIGURE / 2, 0f)) { half(color, front) }
}

private fun DrawScope.half(color: (MuscleGroup) -> Color, front: Boolean) {
    ellipse(27f, 43f, 8.5f, 9f, color(MuscleGroup.Shoulders))
    limb(23f, 58f, 20f, 74f, 10f, color(MuscleGroup.Arms))
    limb(17f, 88f, 13f, 106f, 7.5f, color(MuscleGroup.Arms))
    ellipse(11f, 117f, 4.5f, 5.5f, Plain)
    if (front) {
        drawPath(Chest, color(MuscleGroup.Chest))
        drawPath(Side, Plain)
        drawPath(Abs, color(MuscleGroup.Core))
        drawPath(Obliques, color(MuscleGroup.Core))
        drawPath(Hips, Plain)
    } else {
        drawPath(Back, color(MuscleGroup.Back))
        drawPath(Waist, Plain)
        ellipse(41f, 101f, 8.6f, 8.4f, color(MuscleGroup.Legs))
    }
    limb(40f, 114f, 39f, 142f, 15f, color(MuscleGroup.Legs))
    limb(38f, 160f, 38f, 184f, 10.5f, color(MuscleGroup.Legs))
    ellipse(36f, 197f, 6.5f, 4f, Plain)
}

private fun DrawScope.ellipse(x: Float, y: Float, rx: Float, ry: Float, color: Color) = drawOval(color, Offset(x - rx, y - ry), Size(rx * 2, ry * 2))

private fun DrawScope.limb(x1: Float, y1: Float, x2: Float, y2: Float, width: Float, color: Color) =
    drawLine(color, Offset(x1, y1), Offset(x2, y2), width, StrokeCap.Round)
