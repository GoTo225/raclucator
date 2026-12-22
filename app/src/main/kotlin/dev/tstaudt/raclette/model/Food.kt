package dev.tstaudt.raclette.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.tstaudt.raclette.R

/** The four groups on the pan screen. */
enum class FoodTab(@StringRes val label: Int) {
    Cheese(R.string.tab_cheese),
    Vegetables(R.string.tab_vegetables),
    Meat(R.string.tab_meat),
    Sides(R.string.tab_sides),
}

/** Foods of one kind share the grams per adult between them. How many that are can be changed, see [Formula]. */
enum class Portion(val gramsPerAdult: Int, @StringRes val label: Int) {
    Cheese(200, R.string.portion_cheese),
    Potatoes(250, R.string.portion_potatoes),
    Vegetables(180, R.string.portion_vegetables),
    Meat(120, R.string.portion_meat),
    Tofu(100, R.string.portion_tofu),
    Pickles(60, R.string.portion_pickles),
    Bread(60, R.string.portion_bread),
    Eggs(60, R.string.portion_eggs),
    Salad(40, R.string.portion_salad),
    Dip(60, R.string.portion_dip),
    Topping(20, R.string.portion_topping),
}

/** Declared in shopping list order. */
enum class Food(val tab: FoodTab, val portion: Portion, @StringRes val label: Int, @DrawableRes val image: Int) {
    Raclette(FoodTab.Cheese, Portion.Cheese, R.string.food_raclette, R.drawable.food_raclette),
    Smoked(FoodTab.Cheese, Portion.Cheese, R.string.food_smoked, R.drawable.food_smoked),
    Mozzarella(FoodTab.Cheese, Portion.Cheese, R.string.food_mozzarella, R.drawable.food_mozzarella),
    Goat(FoodTab.Cheese, Portion.Cheese, R.string.food_goat, R.drawable.food_goat),
    Blue(FoodTab.Cheese, Portion.Cheese, R.string.food_blue, R.drawable.food_blue),
    Vegan(FoodTab.Cheese, Portion.Cheese, R.string.food_vegan, R.drawable.food_vegan),
    Gouda(FoodTab.Cheese, Portion.Cheese, R.string.food_gouda, R.drawable.food_gouda),
    Camembert(FoodTab.Cheese, Portion.Cheese, R.string.food_camembert, R.drawable.food_camembert),
    Mountain(FoodTab.Cheese, Portion.Cheese, R.string.food_mountain, R.drawable.food_mountain),

    Potatoes(FoodTab.Sides, Portion.Potatoes, R.string.food_potatoes, R.drawable.food_potato),
    Gherkins(FoodTab.Sides, Portion.Pickles, R.string.food_gherkins, R.drawable.food_gherkin),
    PearlOnions(FoodTab.Sides, Portion.Pickles, R.string.food_pearl_onions, R.drawable.food_pearl),
    Bread(FoodTab.Sides, Portion.Bread, R.string.food_bread, R.drawable.food_bread),
    HerbQuark(FoodTab.Sides, Portion.Dip, R.string.food_herb_quark, R.drawable.food_quark),
    Pineapple(FoodTab.Sides, Portion.Vegetables, R.string.food_pineapple, R.drawable.food_pineapple),
    Eggs(FoodTab.Sides, Portion.Eggs, R.string.food_eggs, R.drawable.food_egg),
    Pears(FoodTab.Sides, Portion.Vegetables, R.string.food_pears, R.drawable.food_pear),
    Salad(FoodTab.Sides, Portion.Salad, R.string.food_salad, R.drawable.food_lettuce),
    GarlicSauce(FoodTab.Sides, Portion.Dip, R.string.food_garlic_sauce, R.drawable.food_garlicdip),
    CocktailSauce(FoodTab.Sides, Portion.Dip, R.string.food_cocktail_sauce, R.drawable.food_cocktail),
    Cranberries(FoodTab.Sides, Portion.Dip, R.string.food_cranberries, R.drawable.food_cranberry),
    FriedOnions(FoodTab.Sides, Portion.Topping, R.string.food_fried_onions, R.drawable.food_friedonion),
    TortillaChips(FoodTab.Sides, Portion.Bread, R.string.food_tortilla_chips, R.drawable.food_chips),
    SmokyBbq(FoodTab.Sides, Portion.Dip, R.string.food_smoky_bbq, R.drawable.food_bbqsmoky),
    HoneyBbq(FoodTab.Sides, Portion.Dip, R.string.food_honey_bbq, R.drawable.food_bbqhoney),
    ChilliBbq(FoodTab.Sides, Portion.Dip, R.string.food_chilli_bbq, R.drawable.food_bbqchili),

    Mushrooms(FoodTab.Vegetables, Portion.Vegetables, R.string.food_mushrooms, R.drawable.food_mushroom),
    Peppers(FoodTab.Vegetables, Portion.Vegetables, R.string.food_peppers, R.drawable.food_pepper),
    Sweetcorn(FoodTab.Vegetables, Portion.Vegetables, R.string.food_sweetcorn, R.drawable.food_corn),
    Tomatoes(FoodTab.Vegetables, Portion.Vegetables, R.string.food_tomatoes, R.drawable.food_tomato),
    RedOnions(FoodTab.Vegetables, Portion.Vegetables, R.string.food_red_onions, R.drawable.food_onion),
    Broccoli(FoodTab.Vegetables, Portion.Vegetables, R.string.food_broccoli, R.drawable.food_broccoli),
    Zucchini(FoodTab.Vegetables, Portion.Vegetables, R.string.food_zucchini, R.drawable.food_zucchini),
    SpringOnions(FoodTab.Vegetables, Portion.Vegetables, R.string.food_spring_onions, R.drawable.food_spring),
    Spinach(FoodTab.Vegetables, Portion.Vegetables, R.string.food_spinach, R.drawable.food_spinach),
    KidneyBeans(FoodTab.Vegetables, Portion.Vegetables, R.string.food_kidney_beans, R.drawable.food_beans),
    Jalapenos(FoodTab.Vegetables, Portion.Pickles, R.string.food_jalapenos, R.drawable.food_jalapeno),
    Olives(FoodTab.Vegetables, Portion.Pickles, R.string.food_olives, R.drawable.food_olive),
    MiniCorn(FoodTab.Vegetables, Portion.Pickles, R.string.food_mini_corn, R.drawable.food_minicorn),

    Bacon(FoodTab.Meat, Portion.Meat, R.string.food_bacon, R.drawable.food_bacon),
    Ham(FoodTab.Meat, Portion.Meat, R.string.food_ham, R.drawable.food_ham),
    Salami(FoodTab.Meat, Portion.Meat, R.string.food_salami, R.drawable.food_salami),
    Chicken(FoodTab.Meat, Portion.Meat, R.string.food_chicken, R.drawable.food_chicken),
    Prawns(FoodTab.Meat, Portion.Meat, R.string.food_prawns, R.drawable.food_shrimp),
    SmokedTofu(FoodTab.Meat, Portion.Tofu, R.string.food_smoked_tofu, R.drawable.food_tofu),
    Beef(FoodTab.Meat, Portion.Meat, R.string.food_beef, R.drawable.food_beef),
    Mince(FoodTab.Meat, Portion.Meat, R.string.food_mince, R.drawable.food_mince),
    Cabanossi(FoodTab.Meat, Portion.Meat, R.string.food_cabanossi, R.drawable.food_cabanossi),
    Tuna(FoodTab.Meat, Portion.Meat, R.string.food_tuna, R.drawable.food_tuna),
    Salmon(FoodTab.Meat, Portion.Meat, R.string.food_salmon, R.drawable.food_salmon),
    VeggieSausages(FoodTab.Meat, Portion.Tofu, R.string.food_veggie_sausages, R.drawable.food_veggiesausage),
    Maultaschen(FoodTab.Meat, Portion.Meat, R.string.food_maultaschen, R.drawable.food_maultaschen),
    VeggieMaultaschen(FoodTab.Meat, Portion.Tofu, R.string.food_veggie_maultaschen, R.drawable.food_veggiemaultaschen),
    BaconBits(FoodTab.Meat, Portion.Meat, R.string.food_bacon_bits, R.drawable.food_baconbits),
    ;

    val isCheese get() = portion == Portion.Cheese
}
