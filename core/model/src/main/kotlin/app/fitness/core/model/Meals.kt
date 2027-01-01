package app.fitness.core.model

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** From strict to open: each kind also eats everything of the kinds before it. */
enum class FoodKind { Vegan, Vegetarian, Egg, NonVegetarian }

/** After [until] it is too late for this meal, and the next one comes. */
enum class MealSlot(val until: LocalTime) { Breakfast(LocalTime.of(11, 0)), Lunch(LocalTime.of(16, 0)), Snack(LocalTime.of(19, 0)), Dinner(LocalTime.MAX) }

/** Where a dish is at home. [All] is known in all of South India. */
enum class Region { All, TamilNadu, Kerala, Karnataka, AndhraTelangana }

/** [portion] is in household measures, such as "3 idli, 1 cup sambar". */
@Serializable
data class Dish(val id: String, val name: String, val portion: String, val slots: Set<MealSlot>, val kind: FoodKind, val region: Region = Region.All)

/** A ready-made week of dish ids, Monday first, with one dish for each [MealSlot]. */
@Serializable
data class MealChart(val kind: FoodKind, val days: List<List<String>>) {
    val week: Map<DayOfWeek, DayMeals>
        get() = DayOfWeek.entries.zip(days).associate { (day, dishes) -> day to DayMeals(MealSlot.entries.zip(dishes.map { Meal(it) }).toMap()) }
}

/** The dishes and charts that come with the app. */
@Serializable
data class Food(val dishes: List<Dish>, val charts: List<MealChart>) {
    private val byId = dishes.associateBy { it.id }

    fun dish(meal: Meal) = byId[meal.dish]

    /** What to offer for a meal. A search looks at every time of the day, so idli can also be lunch. */
    fun choices(slot: MealSlot, kind: FoodKind, region: Region, query: String): List<Dish> {
        val words = query.lowercase().split(' ').filter { it.isNotBlank() }
        return dishes.filter { dish ->
            dish.kind <= kind && (region == Region.All || dish.region == region) &&
                if (words.isEmpty()) slot in dish.slots else words.all { it in dish.name.lowercase() }
        }
    }
}

/** A [dish] of the app, or the user's [own] words. */
@Serializable
data class Meal(val dish: String = "", val own: String = "")

/** A slot that is missing has no meal. */
@Serializable
data class DayMeals(val meals: Map<MealSlot, Meal> = emptyMap()) {
    operator fun get(slot: MealSlot) = meals[slot]
    fun with(slot: MealSlot, meal: Meal?) = DayMeals(if (meal == null) meals - slot else meals + (slot to meal))

    /** The next meal from [time] on that is planned and not [eaten]. Null when nothing is left today. */
    fun next(time: LocalTime, eaten: Set<MealSlot>) = MealSlot.entries.firstOrNull { time < it.until && it in meals && it !in eaten }
}

/** The user's meals. It is what is stored on the phone. When it is not [on], the meals are kept but not shown. */
@Serializable
data class MealPlan(val on: Boolean = false, val kind: FoodKind = FoodKind.Vegetarian, val schedule: WeekSchedule<DayMeals> = WeekSchedule()) {
    fun day(week: Week, day: DayOfWeek) = schedule[week, day] ?: DayMeals()
    fun day(date: LocalDate) = day(Week.of(date), date.dayOfWeek)

    fun use(chart: MealChart, start: LocalDate) = MealPlan(true, chart.kind, schedule.replaceFrom(start, chart.week))
    fun edit(week: Week, changes: Map<DayOfWeek, DayMeals>, scope: EditScope) = copy(schedule = schedule.edit(week, changes, scope))
}
