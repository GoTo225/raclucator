package dev.tstaudt.raclette.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import dev.tstaudt.raclette.R
import dev.tstaudt.raclette.model.RaclettePlan
import dev.tstaudt.raclette.model.ShoppingItem

private val WhatsApp = listOf("com.whatsapp", "com.whatsapp.w4b")

fun Context.shareList(plan: RaclettePlan, items: List<ShoppingItem>) {
    val people = resources.getQuantityString(R.plurals.for_people, plan.people, plan.people)
    val text = "Raclette $people\n\n" + items.joinToString("\n") { (if (it.done) "✓ " else "• ") + weight(it.grams) + " " + getString(it.food.label) }
    startActivity(Intent.createChooser(sendText(text), null))
}

/**
 * Asks the guests what they want. WhatsApp lets no other app fill in one of its own polls, so this is a message with
 * numbered choices. It opens WhatsApp's list of chats, or the usual share sheet when WhatsApp is not there.
 */
fun Context.sharePoll(plan: RaclettePlan) {
    val choices = plan.poll.entries.joinToString("\n\n") { (tab, foods) ->
        "*${getString(tab.label)}*\n" + foods.joinToString("\n") { (i, food) ->
            val grams = plan.gramsOf(food)
            "${i + 1}. ${getString(food.label)}" + if (grams > 0) " (${weight(grams)})" else ""
        }
    }
    val send = sendText(getString(R.string.poll_question) + "\n\n" + choices + "\n\n" + getString(R.string.poll_answer))
    for (app in WhatsApp) {
        try {
            return startActivity(Intent(send).setPackage(app))
        } catch (_: ActivityNotFoundException) {
            // not installed: try the next one
        }
    }
    startActivity(Intent.createChooser(send, null))
}

private fun sendText(text: String) = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
