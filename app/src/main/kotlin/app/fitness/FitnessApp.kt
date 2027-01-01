package app.fitness

import android.app.Application
import app.fitness.core.data.AutoBackup
import app.fitness.core.data.BackupRepository
import app.fitness.core.data.DiaryRepository
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.MealRepository
import app.fitness.core.data.PlanRepository
import app.fitness.core.data.Preferences
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.download.AppUpdates
import app.fitness.core.download.Exercise3dFiles
import app.fitness.feature.workout.WorkoutHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Holds the objects that live as long as the app. */
class FitnessApp : Application(), WorkoutHost {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    override val exercises by lazy { ExerciseRepository(this, scope) }
    val plans by lazy { PlanRepository(this, scope) }
    val meals by lazy { MealRepository(this, scope) }
    override val workouts by lazy { WorkoutRepository(this, scope) }
    val diary by lazy { DiaryRepository(this, scope) }
    val preferences by lazy { Preferences(this) }
    val backups by lazy { BackupRepository(this, plans, meals, diary, workouts, preferences) }
    val autoBackup by lazy { AutoBackup(this, backups, scope) }
    val files by lazy { Exercise3dFiles(this, scope) }

    val updates by lazy { AppUpdates(this, scope, small = !files.bundled) }

    override fun onCreate() {
        super.onCreate()
        exercises // Starts reading the list before the first screen needs it.
        autoBackup // Saves what changed since the last backup.
    }
}
