package app.fitness.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.DoneSet
import app.fitness.core.model.Goal
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// The app is in English only, whatever the phone uses.
private val Language = Locale.ENGLISH
private val ShortDate = DateTimeFormatter.ofPattern("d MMM", Language)
private val LongDate = DateTimeFormatter.ofPattern("EEEE d MMM", Language)

val DayOfWeek.fullName: String get() = getDisplayName(TextStyle.FULL, Language)
val DayOfWeek.shortName: String get() = getDisplayName(TextStyle.SHORT, Language)
val LocalDate.short: String get() = format(ShortDate)
val LocalDate.long: String get() = format(LongDate)

val Goal.range get() = if (min == max) "$min" else "$min–$max"

/** Such as "8–12", "30 s each side" or "20 min". */
@Composable
fun Goal.text(): String {
    val side = if (eachSide) " " + stringResource(R.string.each_side) else ""
    return range + unit.short + side
}

val Goal.Unit.short
    get() = when (this) {
        Goal.Unit.Reps -> ""
        Goal.Unit.Seconds -> " s"
        Goal.Unit.Minutes -> " min"
    }

/** Without ".0", such as "40" or "42.5". */
val Double.kg: String get() = if (this % 1.0 == 0.0) toLong().toString() else toString()

/** Such as "40 kg × 8", "8 reps" or "30 s". */
@Composable
fun DoneSet.text(unit: Goal.Unit): String {
    val kg = weight?.let { it.kg + " kg × " }
    return if (kg == null && unit == Goal.Unit.Reps) stringResource(R.string.reps, amount) else kg.orEmpty() + amount + unit.short
}
