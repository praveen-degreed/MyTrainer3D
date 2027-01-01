package app.fitness.core.model

import java.time.LocalTime

/** Which greeting fits. The night counts as evening. */
enum class DayPart {
    Morning, Afternoon, Evening;

    companion object {
        fun of(time: LocalTime) = when (time.hour) {
            in 4..11 -> Morning
            in 12..16 -> Afternoon
            else -> Evening
        }
    }
}
