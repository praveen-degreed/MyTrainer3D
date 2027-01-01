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
import app.fitness.core.download.Exercise3dFiles
import app.fitness.core.google.GoogleAccount
import app.fitness.feature.account.AppLock
import app.fitness.feature.workout.WorkoutHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

/** Holds the objects that live as long as the app. */
class FitnessApp : Application(), WorkoutHost {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    override val exercises by lazy { ExerciseRepository(this, scope) }
    val plans by lazy { PlanRepository(this, scope) }
    val meals by lazy { MealRepository(this, scope) }
    override val workouts by lazy { WorkoutRepository(this, scope) }
    val diary by lazy { DiaryRepository(this, scope) }
    val preferences by lazy { Preferences(this) }

    /** Null until it is read. */
    val introduced by lazy { preferences.introduced.stateIn(scope, SharingStarted.Eagerly, null) }
    val backups by lazy { BackupRepository(this, plans, meals, diary, workouts, preferences) }
    val google by lazy { GoogleAccount(this) }
    val autoBackup by lazy { AutoBackup(this, backups, google, scope) }
    val lock by lazy { AppLock(preferences, workouts, scope) }
    val files by lazy { Exercise3dFiles(this, scope) }

    val updates by lazy { Updates(this, scope, small = !files.bundled) }

    override fun onCreate() {
        super.onCreate()
        exercises // Starts reading the list before the first screen needs it.
        autoBackup // Saves what changed since the last backup.
    }
}
