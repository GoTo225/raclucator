package dev.tstaudt.raclette.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RaclettePlanTest {
    private val plan = RaclettePlan()

    private fun RaclettePlan.item(food: Food) = shoppingList.single { it.food == food }

    @Test
    fun `four adults and two children need one kilo of cheese`() {
        assertEquals(1000, plan.cheeseGrams)
        assertEquals(Hint.Slices(40), plan.item(Food.Raclette).hint)
        assertEquals(1250, plan.gramsOf(Food.Potatoes))
        assertEquals(Hint.Potatoes(16), plan.item(Food.Potatoes).hint)
    }

    @Test
    fun `foods of one kind share the portion`() {
        assertEquals(300, plan.gramsOf(Food.Mushrooms))
        val more = plan.toggle(Food.Tomatoes)
        assertEquals(230, more.gramsOf(Food.Mushrooms))
        assertEquals(1000, plan.toggle(Food.Goat).cheeseGrams)
    }

    @Test
    fun `a very hungry adult eats one and a half portions`() {
        assertEquals(1200, plan.withGuests(hungry = 2).cheeseGrams)
        assertEquals(plan.adults, plan.withGuests(hungry = 99).hungry)
        assertEquals(1, plan.withGuests(hungry = 3).withGuests(adults = 1).hungry)
    }

    @Test
    fun `meat is only for the others and tofu only for vegetarians`() {
        val withTofu = plan.toggle(Food.SmokedTofu)
        assertEquals(250, withTofu.gramsOf(Food.Bacon))
        assertEquals(Hint.PerPerson(50), withTofu.item(Food.Bacon).hint)
        assertEquals(90, withTofu.gramsOf(Food.SmokedTofu))

        val allVegetarian = withTofu.withGuests(vegetarians = 6)
        assertTrue(allVegetarian.shoppingList.none { it.food.portion == Portion.Meat })
        assertTrue(plan.withGuests(vegetarians = 0).toggle(Food.SmokedTofu).shoppingList.none { it.food == Food.SmokedTofu })
    }

    @Test
    fun `guests stay in range`() {
        assertEquals(1, plan.withGuests(adults = 0).adults)
        assertEquals(0, plan.withGuests(children = -1).children)
        assertEquals(RaclettePlan.MAX_PEOPLE, plan.withGuests(adults = 99).adults)
        // fewer guests than vegetarians: the vegetarians follow
        assertEquals(1, plan.withGuests(vegetarians = 6).withGuests(adults = 1, children = 0).vegetarians)
    }

    @Test
    fun `one grill for eight people`() {
        assertEquals(1, plan.withGuests(adults = 8, children = 0).grills)
        assertEquals(2, plan.withGuests(adults = 9, children = 0).grills)
    }

    @Test
    fun `shopping starts with the first tick and ends with the last`() {
        assertFalse(plan.isShopping)
        assertTrue(plan.toggleDone(Food.Raclette).isShopping)
        assertFalse(plan.copy(done = plan.picks.toSet()).isShopping)
    }

    @Test
    fun `list follows shop order and forgets removed foods`() {
        val foods = plan.shoppingList.map { it.food }
        assertEquals(foods.sorted(), foods)
        val removed = plan.toggleDone(Food.Bacon).toggle(Food.Bacon)
        assertFalse(removed.toggle(Food.Bacon).item(Food.Bacon).done)
        assertTrue(RaclettePlan(picks = emptyList()).shoppingList.isEmpty())
    }

    @Test
    fun `the poll numbers everything in the pan once, group by group`() {
        val poll = plan.poll
        assertEquals(listOf(FoodTab.Cheese, FoodTab.Sides, FoodTab.Vegetables, FoodTab.Meat), poll.keys.toList())
        assertEquals(plan.picks.indices.toList(), poll.values.flatten().map { it.index })
        assertEquals(plan.picks.toSet(), poll.values.flatten().map { it.value }.toSet())
    }

    @Test
    fun `meat is unwanted when everybody is vegetarian`() {
        assertEquals(emptyList<Food>(), plan.unwantedMeat)
        val veggie = plan.toggleDone(Food.Bacon).withGuests(vegetarians = plan.people)
        assertEquals(listOf(Food.Bacon, Food.Salami), veggie.unwantedMeat)
        assertTrue(veggie.shoppingList.none { it.food.portion == Portion.Meat })
        val without = veggie.without(veggie.unwantedMeat)
        assertEquals(plan.picks - listOf(Food.Bacon, Food.Salami), without.picks)
        assertEquals(emptySet<Food>(), without.done)
    }

    @Test
    fun `twenty-six guests fit, however many are children`() {
        val party = plan.withGuests(adults = 20, children = 6)
        assertEquals(26, party.people)
        assertEquals(4, party.grills)
        assertEquals(26, party.withGuests(children = 99).people)
        assertEquals(26, plan.withGuests(adults = 99).people)
        assertEquals(1, plan.withGuests(adults = 8, children = 0).grills)
    }

    @Test
    fun `the formula can be changed and put back`() {
        val more = plan.copy(formula = plan.formula.with(Portion.Cheese, 250).withChildren(100).withHungry(200))
        assertEquals(1500, more.cheeseGrams)
        assertEquals(1750, more.withGuests(hungry = 1).cheeseGrams)
        assertEquals(Formula(), Formula().with(Portion.Cheese, 250).with(Portion.Cheese, 200))
        assertEquals(500, Formula().with(Portion.Bread, 9999).grams(Portion.Bread))
    }

    @Test
    fun `eggs are counted`() {
        assertEquals(Hint.Eggs(5), plan.toggle(Food.Eggs).item(Food.Eggs).hint)
    }

    @Test
    fun `a tick goes when more is needed, and stays when less is`() {
        val bought = plan.toggleDone(Food.Raclette)
        assertEquals(emptySet<Food>(), bought.withGuests(adults = 20).withoutTooLittle(bought).done)
        assertEquals(setOf(Food.Raclette), bought.withGuests(adults = 2).withoutTooLittle(bought).done)
        assertEquals(setOf(Food.Raclette), bought.withoutTooLittle(plan).done)
    }

    @Test
    fun `picked food that nobody eats is named`() {
        assertEquals(emptyList<Food>(), plan.notNeeded)
        assertEquals(listOf(Food.SmokedTofu), plan.withGuests(vegetarians = 0).toggle(Food.SmokedTofu).notNeeded)
        assertEquals(listOf(Food.Bacon, Food.Salami), plan.withGuests(vegetarians = 6).notNeeded)
    }
}
