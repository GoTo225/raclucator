package dev.tstaudt.raclette

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import dev.tstaudt.raclette.model.Food
import dev.tstaudt.raclette.model.Portion
import dev.tstaudt.raclette.model.RaclettePlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Holds the plan and saves every change, so the shopping list survives until the shop. */
class PlannerViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("plan", Context.MODE_PRIVATE)
    private val _plan = MutableStateFlow(load())
    val plan = _plan.asStateFlow()

    /** False until the first "Who's coming?" has been answered. */
    var welcomed = prefs.contains("welcomed") || prefs.contains("adults")
        private set

    fun onWelcomed() {
        welcomed = true
        prefs.edit { putBoolean("welcomed", true) }
    }

    fun update(change: (RaclettePlan) -> RaclettePlan) {
        val plan = change(_plan.value).withoutTooLittle(_plan.value)
        _plan.value = plan
        prefs.edit {
            putInt("adults", plan.adults)
            putInt("children", plan.children)
            putInt("vegetarians", plan.vegetarians)
            putInt("hungry", plan.hungry)
            Portion.entries.forEach { putInt("grams_${it.name}", plan.formula.grams(it)) }
            putInt("child_percent", plan.formula.childPercent)
            putInt("hungry_percent", plan.formula.hungryPercent)
            putString("picks", plan.picks.joinToString(",") { it.name })
            putString("done", plan.done.joinToString(",") { it.name })
        }
    }

    private fun load(): RaclettePlan {
        val default = RaclettePlan()
        val formula = Portion.entries
            .fold(default.formula) { formula, portion -> formula.with(portion, prefs.getInt("grams_${portion.name}", portion.gramsPerAdult)) }
            .withChildren(prefs.getInt("child_percent", default.formula.childPercent))
            .withHungry(prefs.getInt("hungry_percent", default.formula.hungryPercent))
        return default.copy(
            formula = formula,
            picks = foods("picks") ?: default.picks,
            done = foods("done")?.toSet() ?: default.done,
        ).withGuests(
            adults = prefs.getInt("adults", default.adults),
            children = prefs.getInt("children", default.children),
            vegetarians = prefs.getInt("vegetarians", default.vegetarians),
            hungry = prefs.getInt("hungry", default.hungry),
        )
    }

    private fun foods(key: String): List<Food>? =
        prefs.getString(key, null)?.split(",")?.mapNotNull { name -> Food.entries.find { it.name == name } }
}
