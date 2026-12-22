package dev.tstaudt.raclette.ui

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.tstaudt.raclette.R
import dev.tstaudt.raclette.model.Hint
import dev.tstaudt.raclette.model.RaclettePlan
import dev.tstaudt.raclette.model.ShoppingItem
import java.text.NumberFormat
import kotlin.math.ceil

/** What peeks out at the bottom is the first line of the shopping list. */
@Composable
fun ShoppingSheet(
    plan: RaclettePlan,
    update: PlanUpdate,
    open: Boolean,
    onToggleOpen: () -> Unit,
    summaryHeight: Dp,
    height: Dp,
    bottomInset: Dp,
) {
    val items = plan.shoppingList
    val notNeeded = plan.notNeeded
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth().height(height)) {
        Summary(plan, items, open, onToggleOpen, Modifier.height(summaryHeight))
        // hidden while only the summary peeks out, or it would show behind the gesture bar
        val shown by animateFloatAsState(if (open) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "progress shown")
        // a phone held sideways needs the room for the list
        val roomy = height - summaryHeight >= 340.dp
        if (roomy) Progress(plan, items, Modifier.graphicsLayer { alpha = shown })
        Surface(
            Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Box {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp + bottomInset),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (plan.picks.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                stringResource(R.string.list_empty),
                                Modifier.fillMaxWidth().padding(32.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    items(items, key = { it.food }) { item ->
                        ItemRow(item, Modifier.animateItem()) { update { it.toggleDone(item.food) } }
                    }
                    if (notNeeded.isNotEmpty()) {
                        item(key = "not needed") {
                            Text(
                                stringResource(R.string.not_needed, notNeeded.map { stringResource(it.label) }.joinToString()),
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                if (items.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = { context.shareList(plan, items) },
                        // the button hides its text from screen readers, so the icon carries the name
                        icon = { Icon(painterResource(R.drawable.ic_share), contentDescription = stringResource(R.string.share_list)) },
                        text = { Text(stringResource(R.string.share_list)) },
                        expanded = roomy,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 16.dp + bottomInset),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun Summary(plan: RaclettePlan, items: List<ShoppingItem>, open: Boolean, onToggleOpen: () -> Unit, modifier: Modifier) {
    val motion = MaterialTheme.motionScheme
    val turn by animateFloatAsState(if (open) 180f else 0f, motion.defaultSpatialSpec(), label = "chevron")
    val left = items.count { !it.done }
    Row(
        modifier.fillMaxWidth()
            .clickable(onClickLabel = stringResource(if (open) R.string.hide_list else R.string.show_list), role = Role.Button, onClick = onToggleOpen)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = plan.cheeseGrams,
            transitionSpec = {
                val up = if (targetState > initialState) 1 else -1
                (slideInVertically(motion.fastSpatialSpec()) { it / 2 * up } + fadeIn(motion.fastEffectsSpec()))
                    .togetherWith(slideOutVertically(motion.fastSpatialSpec()) { -it / 2 * up } + fadeOut(motion.fastEffectsSpec()))
            },
            label = "amount",
        ) { Text(LocalContext.current.weight(it), style = MaterialTheme.typography.displayMedium, maxLines = 1) }
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.of_cheese), style = MaterialTheme.typography.labelLarge)
            Text(
                when {
                    items.isEmpty() -> stringResource(R.string.nothing_to_buy)
                    left == 0 -> stringResource(R.string.all_in_basket)
                    else -> pluralStringResource(R.plurals.things_to_buy, left, left)
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Box(
            Modifier.size(48.dp).background(CheeseCardPrimary, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) { Icon(painterResource(R.drawable.ic_chevron_up), contentDescription = null, Modifier.rotate(turn), tint = Color.White) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Progress(plan: RaclettePlan, items: List<ShoppingItem>, modifier: Modifier) {
    val done = items.count { it.done }
    val progress by animateFloatAsState(
        if (items.isEmpty()) 0f else done.toFloat() / items.size, MaterialTheme.motionScheme.slowSpatialSpec(), label = "progress",
    )
    Column(modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 14.dp)) {
        Text(
            stringResource(
                R.string.summary,
                pluralStringResource(R.plurals.for_people, plan.people, plan.people),
                pluralStringResource(R.plurals.grills, plan.grills, plan.grills),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        LinearWavyProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
            color = CheeseCardPrimary,
            trackColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f),
        )
        Text(stringResource(R.string.in_basket, done, items.size), style = MaterialTheme.typography.labelLarge)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ItemRow(item: ShoppingItem, modifier: Modifier, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val check by animateFloatAsState(if (item.done) 1f else 0f, motion.defaultSpatialSpec(), label = "check")
    val box by animateColorAsState(if (item.done) colors.tertiary else colors.surfaceContainerHigh, motion.fastEffectsSpec(), label = "box")
    val corner by animateDpAsState(if (item.done) 14.dp else 8.dp, motion.fastSpatialSpec(), label = "corner")
    Surface(
        checked = item.done,
        onCheckedChange = { onClick() },
        modifier = modifier.fillMaxWidth().semantics { role = Role.Checkbox },
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainer,
    ) {
        Row(
            Modifier.heightIn(min = 66.dp).padding(start = 10.dp, end = 14.dp).alpha(if (item.done) 0.75f else 1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(48.dp).background(colors.surface, CircleShape), contentAlignment = Alignment.Center) {
                Image(painterResource(item.food.image), contentDescription = null, Modifier.size(42.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(item.food.label),
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (item.done) TextDecoration.LineThrough else null,
                )
                Text(item.hint.text(), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Text(context.weight(item.grams), style = MaterialTheme.typography.titleLarge)
            val mark = colors.onTertiary
            Box(
                Modifier.size(28.dp).background(box, RoundedCornerShape(corner.coerceIn(0.dp, 14.dp))).drawBehind {
                    if (check > 0.01f) {
                        val u = size.width / 28 * check
                        val start = Offset(-5.5f * u, 0.5f * u) + center
                        val mid = Offset(-1.5f * u, 5f * u) + center
                        drawLine(mark, start, mid, 3.dp.toPx(), StrokeCap.Round)
                        drawLine(mark, mid, Offset(6.5f * u, -4f * u) + center, 3.dp.toPx(), StrokeCap.Round)
                    }
                },
            )
        }
    }
}

@Composable
private fun Hint.text() = when (this) {
    is Hint.Slices -> pluralStringResource(R.plurals.hint_slices, count, count)
    is Hint.Potatoes -> pluralStringResource(R.plurals.hint_potatoes, count, count)
    is Hint.Eggs -> pluralStringResource(R.plurals.hint_eggs, count, count)
    is Hint.PerPerson -> stringResource(R.string.hint_per_person, grams)
}

/** "300 g", or from a kilo on "1.3 kg", rounded up. */
internal fun Context.weight(grams: Int): String {
    if (grams < 1000) return getString(R.string.grams, grams)
    val number = NumberFormat.getNumberInstance(resources.configuration.locales[0]).apply { maximumFractionDigits = 1 }
    return getString(R.string.kilograms, number.format(ceil(grams / 100.0) / 10))
}
