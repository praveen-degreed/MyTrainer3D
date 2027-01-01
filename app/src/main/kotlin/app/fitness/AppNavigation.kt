package app.fitness

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.fitness.core.download.DownloadState
import app.fitness.feature.about.AboutRoute
import app.fitness.feature.exercises.ExerciseListRoute
import app.fitness.feature.exercises.ExerciseRoute
import app.fitness.feature.setup.SetupRoute

private const val SETUP = "setup"
private const val EXERCISES = "exercises"
private const val ABOUT = "about"

@Composable
fun AppNavigation(app: FitnessApp) {
    val controller = rememberNavController()
    val start = remember { if (app.files.state.value is DownloadState.Ready) EXERCISES else SETUP }
    val openSetup = { controller.navigate(SETUP) { launchSingleTop = true } }
    NavHost(controller, start) {
        composable(SETUP) {
            SetupRoute(app.files, onDone = {
                // At the first start there is nothing to go back to.
                if (controller.previousBackStackEntry != null) controller.popBackStack()
                else controller.navigate(EXERCISES) { popUpTo(SETUP) { inclusive = true } }
            })
        }
        composable(EXERCISES) {
            ExerciseListRoute(app.exercises, app.preferences, app.files, { controller.navigate("$EXERCISES/$it") }, openSetup, { controller.navigate(ABOUT) { launchSingleTop = true } })
        }
        composable(ABOUT) { AboutRoute(onBack = { controller.popBackStack() }) }
        composable("$EXERCISES/{id}", listOf(navArgument("id") { type = NavType.StringType })) { entry ->
            ExerciseRoute(entry.arguments!!.getString("id")!!, app.exercises, app.preferences, app.files, { controller.popBackStack() }, openSetup)
        }
    }
}
