package app.fitness.core.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.DayOfWeek
import java.time.LocalDate

class MealsTest {
    private val friday = LocalDate.of(2027, 1, 1)
    private val week = Week.of(friday)
    private val idli = Dish("idli", "Idli with sambar", "3 idli", setOf(MealSlot.Breakfast, MealSlot.Dinner), FoodKind.Vegan)
    private val curdRice = Dish("curd-rice", "Curd rice", "1 cup", setOf(MealSlot.Lunch), FoodKind.Vegetarian, Region.TamilNadu)
    private val fish = Dish("fish", "Rice and fish curry", "1 cup", setOf(MealSlot.Lunch), FoodKind.NonVegetarian, Region.Kerala)
    private val chart = MealChart(FoodKind.Vegetarian, List(7) { listOf("idli", "curd-rice", "idli", "idli") })
    private val food = Food(listOf(idli, curdRice, fish), listOf(chart))

    private fun lunch(kind: FoodKind, region: Region = Region.All, query: String = "") = food.choices(MealSlot.Lunch, kind, region, query)

    @Test
    fun `choices follow the kind of food, the region and the time of the day`() {
        assertEquals(emptyList<Dish>(), lunch(FoodKind.Vegan))
        assertEquals(listOf(curdRice), lunch(FoodKind.Egg))
        assertEquals(listOf(curdRice, fish), lunch(FoodKind.NonVegetarian))
        assertEquals(listOf(fish), lunch(FoodKind.NonVegetarian, Region.Kerala))
    }

    @Test
    fun `a search finds dishes of any time of the day, but keeps the kind of food`() {
        assertEquals(listOf(idli), lunch(FoodKind.Vegetarian, query = "sambar IDLI "))
        assertEquals(emptyList<Dish>(), lunch(FoodKind.Vegetarian, query = "fish"))
    }

    @Test
    fun `a chart starts on the chosen day and repeats`() {
        val plan = MealPlan().use(chart, friday)
        assertTrue(plan.on)
        assertEquals(DayMeals(), plan.day(friday.minusDays(1)))
        for (date in listOf(friday, friday.plusDays(6), friday.plusWeeks(9))) assertEquals(Meal("curd-rice"), plan.day(date)[MealSlot.Lunch])
    }

    @Test
    fun `a meal can be the user's own or nothing, for one week`() {
        val day = MealPlan().use(chart, friday).day(friday).with(MealSlot.Lunch, Meal(own = "Curry of my mother")).with(MealSlot.Snack, null)
        val plan = MealPlan().use(chart, friday).edit(week, mapOf(DayOfWeek.FRIDAY to day), EditScope.OnlyThisWeek)
        assertEquals("Curry of my mother", plan.day(friday)[MealSlot.Lunch]!!.own)
        assertNull(plan.day(friday)[MealSlot.Snack])
        assertEquals(chart.week[DayOfWeek.FRIDAY], plan.day(friday.plusWeeks(1)))
    }

    @Test
    fun `meals survive saving, and an older diary still opens`() {
        val plan = MealPlan().use(chart, friday)
        assertEquals(plan, Json.decodeFromString<MealPlan>(Json.encodeToString(plan)))
        val old = Json.decodeFromString<Diary>("""{"days":{"${friday.toEpochDay()}":{"weight":74.5,"minutes":15}}}""")
        assertEquals(DayLog(weight = 74.5, minutes = 15), old[friday])
        assertEquals(setOf(MealSlot.Lunch), old.change(friday) { it.toggle(MealSlot.Lunch) }[friday].eaten)
    }

    @Test
    fun `the next meal is the first one that is not too late and not eaten`() {
        val day = DayMeals(mapOf(MealSlot.Breakfast to Meal("idli"), MealSlot.Lunch to Meal("rice"), MealSlot.Dinner to Meal("dosa")))
        fun next(time: String, vararg eaten: MealSlot) = day.next(LocalTime.parse(time), eaten.toSet())
        assertEquals(MealSlot.Breakfast, next("08:00"))
        assertEquals(MealSlot.Lunch, next("08:00", MealSlot.Breakfast))
        assertEquals(MealSlot.Lunch, next("11:00"))
        assertEquals(MealSlot.Dinner, next("17:00"))
        assertEquals(null, next("21:00", MealSlot.Dinner))
    }
}
