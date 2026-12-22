package dev.tstaudt.raclette.model

import kotlin.math.ceil
import kotlin.math.roundToInt

data class ShoppingItem(val food: Food, val grams: Int, val hint: Hint, val done: Boolean)

sealed interface Hint {
    data class Slices(val count: Int) : Hint
    data class Potatoes(val count: Int) : Hint
    data class Eggs(val count: Int) : Hint
    data class PerPerson(val grams: Int) : Hint
}

/** Who is coming, what goes into the pan (in the order it was picked), and what is already in the basket. */
data class RaclettePlan(
    val adults: Int = 4,
    val children: Int = 2,
    val vegetarians: Int = 1,
    /** Adults who eat more than one portion. */
    val hungry: Int = 0,
    val formula: Formula = Formula(),
    val picks: List<Food> = listOf(
        Food.Raclette, Food.Potatoes, Food.Gherkins, Food.PearlOnions, Food.Mushrooms,
        Food.Peppers, Food.Sweetcorn, Food.Bacon, Food.Salami,
    ),
    val done: Set<Food> = emptySet(),
) {
    val people get() = adults + children

    /** One grill has room for eight little pans. */
    val grills get() = grillsFor(people)

    val cheeseGrams get() = picks.filter { it.isCheese }.sumOf(::gramsOf)

    val shoppingList: List<ShoppingItem>
        get() = picks.sorted().mapNotNull { food ->
            val grams = gramsOf(food)
            if (grams == 0) null else ShoppingItem(food, grams, hintFor(food, grams), food in done)
        }

    /** Meat that was picked although everybody is vegetarian. It is not on the shopping list. */
    val unwantedMeat get() = if (vegetarians == people) picks.filter { it.portion == Portion.Meat } else emptyList()

    /** What is in the pan by group, numbered from 0, for the guests to choose from. */
    val poll: Map<FoodTab, List<IndexedValue<Food>>> get() = picks.sorted().withIndex().groupBy { it.value.tab }

    /** Picked, but nobody who is coming eats it. */
    val notNeeded get() = picks.sorted().filter { gramsOf(it) == 0 }

    /** Something is in the basket and something is still missing: the app then opens on the list. */
    val isShopping get() = shoppingList.let { list -> list.any { it.done } && list.any { !it.done } }

    /** Grams to buy, rounded up to the next 10 g. */
    fun gramsOf(food: Food): Int {
        val portions = adults + (children * formula.childPercent + hungry * (formula.hungryPercent - 100)) / 100.0
        val share = eatersOf(food).toDouble() / people / picks.count { it.portion == food.portion }
        return ceil(formula.grams(food.portion) * portions * share / 10 - ROUNDING_SLACK).toInt() * 10
    }

    fun withGuests(adults: Int = this.adults, children: Int = this.children, vegetarians: Int = this.vegetarians, hungry: Int = this.hungry): RaclettePlan {
        val a = adults.coerceIn(1, MAX_PEOPLE)
        val c = children.coerceIn(0, MAX_PEOPLE - a)
        return copy(adults = a, children = c, vegetarians = vegetarians.coerceIn(0, a + c), hungry = hungry.coerceIn(0, a))
    }

    fun toggle(food: Food) =
        if (food in picks) copy(picks = picks - food, done = done - food) else copy(picks = picks + food)

    fun without(foods: List<Food>) = copy(picks = picks - foods, done = done - foods)

    fun toggleDone(food: Food) = copy(done = if (food in done) done - food else done + food)

    /** What is in the basket is no longer enough when more of it is needed than [before]. */
    fun withoutTooLittle(before: RaclettePlan) = copy(done = done.filter { gramsOf(it) <= before.gramsOf(it) }.toSet())

    private fun eatersOf(food: Food) = when (food.portion) {
        Portion.Meat -> people - vegetarians
        Portion.Tofu -> vegetarians
        else -> people
    }

    private fun hintFor(food: Food, grams: Int) = when (food.portion) {
        Portion.Cheese -> Hint.Slices(ceil(grams / 25.0).toInt())
        Portion.Potatoes -> Hint.Potatoes(ceil(grams / 80.0).toInt())
        Portion.Eggs -> Hint.Eggs(ceil(grams / 60.0).toInt())
        else -> Hint.PerPerson((grams.toDouble() / eatersOf(food)).roundToInt())
    }

    companion object {
        const val MAX_PEOPLE = 26
        const val PEOPLE_PER_GRILL = 8
        fun grillsFor(people: Int) = (people + PEOPLE_PER_GRILL - 1) / PEOPLE_PER_GRILL

        /** Keeps 200.00000001 from being rounded up to 210. */
        private const val ROUNDING_SLACK = 1e-6
    }
}
