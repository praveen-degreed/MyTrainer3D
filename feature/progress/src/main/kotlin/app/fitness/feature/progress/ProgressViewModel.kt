package app.fitness.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.MuscleGroup
import app.fitness.core.model.Point
import app.fitness.core.model.Week
import app.fitness.core.model.activeMinutes
import app.fitness.core.model.bestWeights
import app.fitness.core.model.goodWeeksInARow
import app.fitness.core.model.liftsByUse
import app.fitness.core.model.setsByGroup
import app.fitness.core.model.trainedDays
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** [weeks] is how many good weeks follow each other. [lifts] are the most used exercises with their best weights. */
internal data class ProgressState(
    val today: LocalDate, val weeks: Int, val trained: Set<LocalDate>, val sets: Map<MuscleGroup, Double>,
    val lifts: List<Lift>, val minutes: Int, val bodyWeights: List<Point>,
) {
    data class Lift(val name: String, val weights: List<Point>)
}

internal class ProgressViewModel(workouts: WorkoutRepository, diary: DiaryRepository, exercises: ExerciseRepository) : ViewModel() {
    /** Null until it is loaded. The date is read again each time the screen comes back. */
    val state: StateFlow<ProgressState?> = combine(
        workouts.history, diary.diary, flow { emit(LocalDate.now()) }, flow { emit(exercises.exercises().associateBy { it.id }) },
    ) { history, diary, today, all ->
        val week = Week.of(today)
        val lifts = history.liftsByUse().mapNotNull(all::get).take(LIFTS).map { ProgressState.Lift(it.name, history.bestWeights(it.id)) }
        ProgressState(
            today, history.goodWeeksInARow(today), history.trainedDays(), history.setsByGroup(week, all), lifts, activeMinutes(week, history, diary), diary.weights,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(1_000), null)

    private companion object {
        const val LIFTS = 8
    }
}
