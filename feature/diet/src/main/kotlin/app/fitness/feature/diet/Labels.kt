package app.fitness.feature.diet

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.fitness.core.model.DayMeals
import app.fitness.core.model.Food
import app.fitness.core.model.FoodKind
import app.fitness.core.model.Meal
import app.fitness.core.model.MealSlot
import app.fitness.core.model.Region

@Composable
internal fun FoodKind.label() = stringResource(
    when (this) {
        FoodKind.Vegan -> R.string.vegan
        FoodKind.Vegetarian -> R.string.vegetarian
        FoodKind.Egg -> R.string.with_egg
        FoodKind.NonVegetarian -> R.string.non_vegetarian
    },
)

@Composable
internal fun MealSlot.label() = stringResource(
    when (this) {
        MealSlot.Breakfast -> R.string.breakfast
        MealSlot.Lunch -> R.string.lunch
        MealSlot.Snack -> R.string.snack
        MealSlot.Dinner -> R.string.dinner
    },
)

@Composable
internal fun Region.label() = stringResource(
    when (this) {
        Region.All -> R.string.south_india
        Region.TamilNadu -> R.string.tamil_nadu
        Region.Kerala -> R.string.kerala
        Region.Karnataka -> R.string.karnataka
        Region.AndhraTelangana -> R.string.andhra_telangana
    },
)

internal fun Food.nameOf(meal: Meal) = dish(meal)?.name ?: meal.own

@Composable
internal fun Food.title(meal: Meal?) = meal?.let(::nameOf) ?: stringResource(R.string.no_meal)

/** How much of it. Empty when there is no meal. */
@Composable
internal fun Food.portion(meal: Meal?) = if (meal == null) "" else dish(meal)?.portion ?: stringResource(R.string.own_meal)

/** The main meal of the day stands for the day. */
@Composable
internal fun Food.summary(day: DayMeals) =
    (day[MealSlot.Lunch] ?: day.meals.values.firstOrNull())?.let(::nameOf) ?: stringResource(R.string.no_meals)
