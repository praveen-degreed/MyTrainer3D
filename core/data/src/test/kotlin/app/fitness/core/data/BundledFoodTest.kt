package app.fitness.core.data

import app.fitness.core.model.FoodKind
import app.fitness.core.model.Meal
import app.fitness.core.model.MealSlot
import app.fitness.core.model.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Checks the real file that ships in the app. */
class BundledFoodTest {
    private val food = parseFood(File("src/main/assets/food.json").readText())

    /** The mildest kind of food that may hold each of these words. */
    private val limits = mapOf(
        FoodKind.Vegetarian to listOf("curd", "ghee", "paneer", "milk", "raita", "moru", "pongal", "bisi bele", "rava idli", "biryani"),
        FoodKind.Egg to listOf("egg"),
        FoodKind.NonVegetarian to listOf("chicken", "fish", "mutton", "prawn"),
    )

    @Test
    fun `no dish holds something its kind does not eat`() {
        for (dish in food.dishes) for ((kind, words) in limits) for (word in words) {
            if (Regex("\\b$word").containsMatchIn("${dish.name} ${dish.portion}".lowercase())) assertTrue("${dish.name}: $word", dish.kind >= kind)
        }
    }

    @Test
    fun `dishes are complete and have different names`() {
        assertEquals(food.dishes.size, food.dishes.map { it.id }.toSet().size)
        assertEquals(food.dishes.size, food.dishes.map { it.name }.toSet().size)
        assertTrue(food.dishes.all { it.portion.isNotBlank() && it.slots.isNotEmpty() })
    }

    @Test
    fun `each kind of food has one chart of 7 full days that fits it`() {
        assertEquals(FoodKind.entries.toSet(), food.charts.map { it.kind }.toSet())
        assertEquals(FoodKind.entries.size, food.charts.size)
        for (chart in food.charts) {
            assertEquals(7, chart.days.size)
            for (day in chart.days) {
                assertEquals("${chart.kind}: $day", MealSlot.entries.size, day.toSet().size)
                for ((slot, id) in MealSlot.entries.zip(day)) {
                    val dish = food.dish(Meal(id)) ?: error("No dish $id")
                    assertTrue("${chart.kind}, $slot: $id", slot in dish.slots && dish.kind <= chart.kind)
                }
            }
        }
    }

    @Test
    fun `there is something to swap for everyone`() {
        for (slot in MealSlot.entries) assertTrue("$slot", food.choices(slot, FoodKind.Vegan, Region.All, "").size >= 5)
    }
}
