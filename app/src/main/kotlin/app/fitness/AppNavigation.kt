package app.fitness

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.fitness.core.download.DownloadState
import app.fitness.feature.about.AboutRoute
import app.fitness.feature.about.SettingsRoute
import app.fitness.feature.exercises.ExerciseListRoute
import app.fitness.feature.exercises.ExerciseRoute
import app.fitness.feature.plan.AddToPlanRoute
import app.fitness.feature.plan.DayRoute
import app.fitness.feature.plan.PlanRoute
import app.fitness.feature.plan.TemplateRoute
import app.fitness.feature.plan.TemplatesRoute
import app.fitness.feature.setup.SetupRoute
import app.fitness.feature.update.UpdateCard
import app.fitness.feature.update.VersionInfo
import app.fitness.feature.workout.FinishedRoute
import app.fitness.feature.workout.HistoryRoute
import app.fitness.feature.workout.ResumeBar
import app.fitness.feature.workout.WorkoutRoute
import java.time.LocalDate
import app.fitness.core.ui.R as UiR

private const val SETUP = "setup"
private const val PLAN = "plan"
private const val TEMPLATES = "templates"
private const val EXERCISES = "exercises"
private const val WORKOUT = "workout"
private const val HISTORY = "history"
private const val SETTINGS = "settings"
private const val ABOUT = "about"

private enum class Tab(val route: String, @param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    Plan(PLAN, R.string.tab_plan, UiR.drawable.ic_plan),
    Exercises(EXERCISES, R.string.tab_exercises, UiR.drawable.ic_exercises),
}

@Composable
fun AppNavigation(app: FitnessApp) {
    val controller = rememberNavController()
    val start = remember { if (app.files.state.value is DownloadState.Ready) PLAN else SETUP }
    val open = { route: String -> controller.navigate(route) { launchSingleTop = true } }
    val back: () -> Unit = { controller.popBackStack() }
    val openSetup = { open(SETUP) }
    val id = listOf(navArgument("id") { type = NavType.StringType })
    val route = controller.currentBackStackEntryAsState().value?.destination?.route
    Column {
        NavHost(controller, start, Modifier.weight(1f)) {
            composable(SETUP) {
                SetupRoute(app.files, onDone = {
                    // At the first start there is nothing to go back to.
                    if (controller.previousBackStackEntry != null) back()
                    else controller.navigate(PLAN) { popUpTo(SETUP) { inclusive = true } }
                })
            }
            composable(PLAN) {
                PlanRoute(
                    app.plans, app.workouts, { open("$PLAN/${it.toEpochDay()}") }, { open(TEMPLATES) }, { open(SETTINGS) },
                    onWorkout = { open(WORKOUT) }, onFinished = { open("$HISTORY/$it") }, onHistory = { open(HISTORY) }, notice = { UpdateCard(app.updates) },
                )
            }
            composable("$PLAN/{day}", listOf(navArgument("day") { type = NavType.LongType })) { entry ->
                DayRoute(
                    LocalDate.ofEpochDay(entry.arguments!!.getLong("day")), app.plans, app.workouts, app.exercises, { open("$EXERCISES/$it?planning=true") },
                    onWorkout = { controller.navigate(WORKOUT) { popUpTo(PLAN) } }, back,
                )
            }
            composable(WORKOUT) {
                WorkoutRoute(
                    app.workouts, app.exercises, app.preferences, app.files, { open("$EXERCISES/$it?planning=true") },
                    onFinished = { controller.navigate("$HISTORY/$it?done=true") { popUpTo(WORKOUT) { inclusive = true } } }, back,
                )
            }
            composable(HISTORY) { HistoryRoute(app.workouts, { open("$HISTORY/$it") }, back) }
            composable("$HISTORY/{start}?done={done}", listOf(navArgument("start") { type = NavType.LongType }, navArgument("done") { type = NavType.BoolType; defaultValue = false })) { entry ->
                val arguments = entry.arguments!!
                FinishedRoute(arguments.getLong("start"), arguments.getBoolean("done"), app.workouts, app.exercises, { open("$EXERCISES/$it?planning=true") }, back)
            }
            composable(TEMPLATES) { TemplatesRoute(app.plans, app.exercises, { open("$TEMPLATES/$it") }, back) }
            composable("$TEMPLATES/{id}", id) { entry ->
                TemplateRoute(
                    entry.arguments!!.getString("id")!!, app.plans, app.exercises, { open("$EXERCISES/$it?planning=true") },
                    onUsed = { controller.popBackStack(PLAN, inclusive = false) }, back,
                )
            }
            composable(EXERCISES) {
                ExerciseListRoute(app.exercises, app.preferences, app.files, { open("$EXERCISES/$it") }, openSetup, { open(SETTINGS) })
            }
            composable("$EXERCISES/{id}?planning={planning}", id + navArgument("planning") { type = NavType.BoolType; defaultValue = false }) { entry ->
                val exercise = entry.arguments!!.getString("id")!!
                val addToPlan = { open("$EXERCISES/$exercise/add") }.takeUnless { entry.arguments!!.getBoolean("planning") }
                ExerciseRoute(exercise, app.exercises, app.preferences, app.workouts, app.files, back, openSetup, addToPlan)
            }
            composable("$EXERCISES/{id}/add", id) { entry -> AddToPlanRoute(entry.arguments!!.getString("id")!!, app.plans, app.exercises, back) }
            composable(ABOUT) { AboutRoute(back) }
            composable(SETTINGS) { SettingsRoute(back, { open(ABOUT) }, version = { VersionInfo(app.updates) }) }
        }
        if (Tab.entries.any { it.route == route }) {
            ResumeBar(app.workouts) { open(WORKOUT) }
            Tabs(route, controller)
        }
    }
}

@Composable
private fun Tabs(route: String?, controller: NavController) = NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
    for (tab in Tab.entries) NavigationBarItem(
        selected = tab.route == route,
        onClick = {
            controller.navigate(tab.route) {
                popUpTo(controller.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        icon = { Icon(painterResource(tab.icon), null) },
        label = { Text(stringResource(tab.title)) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onSecondary, indicatorColor = MaterialTheme.colorScheme.secondary,
            selectedTextColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}
