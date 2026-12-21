package dev.tstaudt.raclette.model

/** How much everybody eats. Starts with the usual amounts and can be changed in the settings. */
data class Formula(
    /** Grams per adult, only where they differ from the usual ones. */
    private val changed: Map<Portion, Int> = emptyMap(),
    /** Percent of an adult's portion. */
    val childPercent: Int = 50,
    val hungryPercent: Int = 150,
) {
    fun grams(portion: Portion) = changed[portion] ?: portion.gramsPerAdult

    fun with(portion: Portion, grams: Int): Formula {
        val g = grams.coerceIn(GRAMS)
        return copy(changed = if (g == portion.gramsPerAdult) changed - portion else changed + (portion to g))
    }

    fun withChildren(percent: Int) = copy(childPercent = percent.coerceIn(CHILD))

    fun withHungry(percent: Int) = copy(hungryPercent = percent.coerceIn(HUNGRY))

    companion object {
        const val STEP = 10
        val GRAMS = 10..500
        val CHILD = 10..100
        val HUNGRY = 100..300
    }
}
