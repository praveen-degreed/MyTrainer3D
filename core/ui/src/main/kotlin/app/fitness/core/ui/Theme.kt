package app.fitness.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF14171C)
private val SecondInk = Color(0xFF4A525D)
private val Steel = Color(0xFFE6E9ED)
private val Line = Color(0xFFDFE3E8)
private val Outline = Color(0xFFB4BBC5)

/** Main action, trained muscles and "done". Never decoration. */
private val MuscleRed = Color(0xFFD3352B)

private val Barlow = FontFamily(Font(R.font.barlow_regular), Font(R.font.barlow_semibold, FontWeight.SemiBold))
private val BarlowCondensed = FontFamily(Font(R.font.barlowcondensed_bold, FontWeight.Bold))

private fun heading(size: Int) = TextStyle(fontFamily = BarlowCondensed, fontWeight = FontWeight.Bold, fontSize = size.sp, lineHeight = (size * 1.1).sp)
private fun text(size: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Barlow, fontWeight = weight, fontSize = size.sp, lineHeight = (size * 1.4).sp)

@Composable
fun AppTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(
        primary = MuscleRed, onPrimary = Color.White, secondary = Ink, onSecondary = Color.White,
        background = Color.White, onBackground = Ink, surface = Color.White, onSurface = Ink,
        surfaceVariant = Steel, onSurfaceVariant = SecondInk, outline = Outline, outlineVariant = Line, error = MuscleRed,
        surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White, surfaceContainer = Color.White, surfaceContainerHigh = Color.White, surfaceContainerHighest = Steel,
    ),
    typography = Typography(
        headlineLarge = heading(34), headlineMedium = heading(24), bodyLarge = text(16), bodyMedium = text(15),
        titleMedium = text(16, FontWeight.SemiBold), labelLarge = text(16, FontWeight.SemiBold),
    ),
    content = content,
)
