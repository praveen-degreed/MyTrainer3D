package app.fitness

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.fitness.core.download.DownloadState
import app.fitness.core.model.Plan
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.title
import app.fitness.feature.about.AboutRoute
import app.fitness.feature.about.SettingsRoute
import app.fitness.feature.account.FirstStart
import app.fitness.feature.account.HideInRecents
import app.fitness.feature.account.LockOffer
import app.fitness.feature.account.LockScreen
import app.fitness.feature.account.NameAndBodyRoute
import app.fitness.feature.account.ProfileRoute
import app.fitness.feature.diet.DietRoute
import app.fitness.feature.diet.DietRow
import app.fitness.feature.diet.MealDayRoute
import app.fitness.feature.diet.MealWeek
import app.fitness.feature.diet.MealsToday
import app.fitness.feature.diet.NextMeal
import app.fitness.feature.exercises.ExerciseListRoute
import app.fitness.feature.exercises.ExerciseRoute
import app.fitness.feature.plan.AddToPlanRoute
import app.fitness.feature.plan.DayRoute
import app.fitness.feature.plan.PlanEditRoute
import app.fitness.feature.plan.PlanRoute
import app.fitness.feature.plan.TemplateRoute
import app.fitness.feature.plan.TemplatesRoute
import app.fitness.feature.progress.ChartsRoute
import app.fitness.feature.progress.ProgressRoute
import app.fitness.feature.setup.SetupRoute
import app.fitness.feature.today.TodayRoute
import app.fitness.feature.today.TrackerRoute
import app.fitness.feature.workout.ChooseRoute
import app.fitness.feature.workout.FinishedRoute
import app.fitness.feature.workout.HistoryRoute
import app.fitness.feature.workout.Look
import app.fitness.feature.workout.PastRoute
import app.fitness.feature.workout.PickRoute
import app.fitness.feature.workout.ResumeBar
import app.fitness.feature.workout.WorkoutRoute
import java.time.LocalDate

private const val SETUP = "setup"
private const val TODAY = "today"
private const val PROGRESS = "progress"
private const val PLAN = "plan"
private const val TEMPLATES = "templates"
private const val MEALS = "meals"
private const val EXERCISES = "exercises"
private const val WORKOUT = "workout"
private const val CHOOSE = "choose"
private const val PICK = "pick"
private const val PAST = "past"
private const val TRACKER = "tracker"
private const val CHARTS = "charts"
private const val PLAN_EDIT = "plan-edit"
private const val HISTORY = "history"
private const val SETTINGS = "settings"
private const val ABOUT = "about"
private const val PROFILE = "profile"
private const val NAME = "name"

private enum class Tab(val route: String, @param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    Today(TODAY, UiR.string.today, UiR.drawable.ic_today),
    Plan(PLAN, R.string.tab_plan, UiR.drawable.ic_plan),
    Exercises(EXERCISES, R.string.tab_exercises, UiR.drawable.ic_exercises),
    Progress(PROGRESS, R.string.tab_progress, UiR.drawable.ic_progress),
}

/** The lock comes before everything else, and then the questions of the first start. */
@Composable
fun AppNavigation(app: FitnessApp) {
    val locked by app.lock.locked.collectAsStateWithLifecycle()
    // Brings the user back to the screen that they left.
    val screens = rememberSaveableStateHolder()
    HideInRecents(app.preferences)
    when (locked) {
        null -> Blank()
        true -> LockScreen(app.lock::unlock)
        false -> screens.SaveableStateProvider("open") { Opened(app) }
    }
}

@Composable
private fun Blank() = Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))

@Composable
private fun Opened(app: FitnessApp) {
    val introduced by app.introduced.collectAsStateWithLifecycle()
    when (introduced) {
        null -> Blank()
        // The app opens by itself as soon as the answers are saved.
        false -> FirstStart(app.google, app.backups, app.autoBackup, app.preferences, app.exercises, app.files)
        true -> {
            Screens(app)
            LockOffer(app.preferences, app.autoBackup)
        }
    }
}

@Composable
private fun Screens(app: FitnessApp) {
    val controller = rememberNavController()
    val start = remember { if (app.files.state.value is DownloadState.Ready) TODAY else SETUP }
    val open = { route: String -> controller.navigate(route) { launchSingleTop = true } }
    val back: () -> Unit = { controller.popBackStack() }
    val openSetup = { open(SETUP) }
    val openDay = { date: LocalDate -> open("$PLAN/${date.toEpochDay()}") }
    val openMeals = { date: LocalDate -> open("$MEALS/${date.toEpochDay()}") }
    val openFinished = { start: Long -> open("$HISTORY/$start") }
    val openAdded = { start: Long -> open("$HISTORY/$start?look=${Look.Added}") }
    /** From a place where "Add to plan" makes no sense. */
    val openWhileBusy = { exercise: String -> open("$EXERCISES/$exercise?planning=true") }
    val id = listOf(navArgument("id") { type = NavType.StringType })
    val route = controller.currentBackStackEntryAsState().value?.destination?.route
    Column {
        NavHost(controller, start, Modifier.weight(1f)) {
            composable(SETUP) {
                SetupRoute(app.files, onDone = {
                    // At the first start there is nothing to go back to.
                    if (controller.previousBackStackEntry != null) back()
                    else controller.navigate(TODAY) { popUpTo(SETUP) { inclusive = true } }
                })
            }
            composable(TODAY) {
                TodayRoute(
                    app.plans, app.workouts, app.diary, app.exercises, app.preferences, app.files, openDay, openFinished, openWhileBusy,
                    onWorkout = { open(WORKOUT) }, onChoose = { open(CHOOSE) }, onTemplates = { open(TEMPLATES) }, onProfile = { open(PROFILE) },
                    onTracker = { open(TRACKER) }, notice = { app.updates.Notice() }, meal = { NextMeal(app.meals, app.diary, openMeals) },
                )
            }
            composable(TRACKER) {
                TrackerRoute(app.plans, app.workouts, app.diary, app.exercises, app.preferences, back) { MealsToday(app.meals, app.diary, openMeals) }
            }
            composable(PROGRESS) { ProgressRoute(app.workouts, app.exercises, { open(PAST) }, { open(CHARTS) }) }
            composable(CHARTS) { ChartsRoute(app.workouts, app.diary, app.exercises, { open(HISTORY) }, back) }
            composable(PAST) {
                PastRoute(app.plans, app.workouts, app.exercises, { controller.navigate("$HISTORY/$it?look=${Look.Added}") { popUpTo(PAST) { inclusive = true } } }, back)
            }
            composable(PLAN) {
                PlanRoute(app.plans, app.workouts, app.exercises, openDay, openFinished, { open(WORKOUT) }, openAdded, { open(TEMPLATES) }, { open(PLAN_EDIT) })
            }
            composable(PLAN_EDIT) {
                PlanEditRoute(app.plans, app.workouts, app.meals, openDay, openFinished, { open(TEMPLATES) }, { open(MEALS) }, back) { week ->
                    MealWeek(week, app.meals, openMeals)
                }
            }
            composable("$PLAN/{day}", listOf(navArgument("day") { type = NavType.LongType })) { entry ->
                DayRoute(
                    LocalDate.ofEpochDay(entry.arguments!!.getLong("day")), app.plans, app.workouts, app.exercises, openWhileBusy,
                    onWorkout = { controller.navigate(WORKOUT) { popUpTo("$PLAN/{day}") { inclusive = true } } }, back,
                )
            }
            composable(MEALS) { DietRoute(app.meals, back) }
            composable("$MEALS/{day}", listOf(navArgument("day") { type = NavType.LongType })) { entry ->
                MealDayRoute(LocalDate.ofEpochDay(entry.arguments!!.getLong("day")), app.meals, back)
            }
            composable(WORKOUT) {
                WorkoutRoute(
                    app.workouts, app.exercises, app.preferences, app.files, openWhileBusy,
                    onFinished = { controller.navigate("$HISTORY/$it?look=${Look.Done}") { popUpTo(WORKOUT) { inclusive = true } } }, onPick = { open(PICK) }, back,
                )
            }
            composable(CHOOSE) {
                ChooseRoute(app.plans, app.workouts, app.exercises, { controller.navigate(WORKOUT) { popUpTo(CHOOSE) { inclusive = true } } }, { open(PICK) }, back)
            }
            composable(PICK) {
                PickRoute(app.workouts, app.exercises, {
                    // Back to the workout that gets one more, or to the one that starts with it.
                    if (!controller.popBackStack(WORKOUT, inclusive = false)) controller.navigate(WORKOUT) { popUpTo(CHOOSE) { inclusive = true } }
                }, back)
            }
            composable(HISTORY) { HistoryRoute(app.workouts, openFinished, back) }
            composable("$HISTORY/{start}?look={look}", listOf(navArgument("start") { type = NavType.LongType }, navArgument("look") { defaultValue = Look.Later.name })) { entry ->
                val arguments = entry.arguments!!
                FinishedRoute(arguments.getLong("start"), Look.valueOf(arguments.getString("look")!!), app.workouts, app.exercises, app.preferences, openWhileBusy, back)
            }
            composable(TEMPLATES) { TemplatesRoute(app.plans, app.exercises, { open("$TEMPLATES/$it") }, back) }
            composable("$TEMPLATES/{id}", id) { entry ->
                TemplateRoute(
                    entry.arguments!!.getString("id")!!, app.plans, app.exercises, openWhileBusy,
                    onUsed = { controller.popBackStack(TEMPLATES, inclusive = true) }, back,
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
            composable(PROFILE) {
                ProfileRoute(
                    app.plans, app.workouts, app.diary, app.preferences, app.autoBackup, app.backups, app.google, back,
                    onWorkout = { open(WORKOUT) }, onPlans = { open(TEMPLATES) }, onEdit = { open(NAME) }, onSettings = { open(SETTINGS) },
                    meal = { NextMeal(app.meals, app.diary, openMeals) }, diet = { DietRow(app.meals) { open(MEALS) } },
                )
            }
            composable(NAME) { NameAndBodyRoute(app.preferences, app.exercises, app.files, back) }
            composable(SETTINGS) { SettingsRoute(app.backups, app.autoBackup, back, { open(ABOUT) }, version = { app.updates.Version() }) }
        }
        if (Tab.entries.any { it.route == route }) {
            // Today has its own button for it.
            if (route != TODAY) ResumeBar(app.workouts) { open(WORKOUT) }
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
        // Four names must fit next to each other, so they grow less than other text.
        label = { Text(stringResource(tab.title), fontSize = 12.sp * (1.3f / LocalDensity.current.fontScale).coerceAtMost(1f), softWrap = false) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onSecondary, indicatorColor = MaterialTheme.colorScheme.secondary,
            selectedTextColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}
