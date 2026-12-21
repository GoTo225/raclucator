package dev.tstaudt.raclette.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.tstaudt.raclette.model.Food
import dev.tstaudt.raclette.model.FoodTab
import dev.tstaudt.raclette.model.RaclettePlan
import dev.tstaudt.raclette.ui.art.PAN_SCENE_RATIO
import dev.tstaudt.raclette.ui.art.PanScene

@Composable
fun PanScreen(plan: RaclettePlan, update: PlanUpdate, covered: Boolean, padding: PaddingValues) {
    var tab by rememberSaveable { mutableStateOf(FoodTab.Cheese) }
    val scene: @Composable (Modifier) -> Unit = { PanScene(plan.picks, covered, it) }
    val tabs: @Composable () -> Unit = { ChoiceButtons(FoodTab.entries, tab, { it.label }) { tab = it } }
    val tiles: @Composable () -> Unit = {
        Food.entries.filter { it.tab == tab }.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { food ->
                    FoodTile(food, food in plan.picks, Modifier.weight(1f)) { update { it.toggle(food) } }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    val scroll = key(tab) { rememberScrollState() }
    val bottom = padding.calculateBottomPadding()
    val gap = Arrangement.spacedBy(8.dp)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val room = maxHeight - minOf(maxWidth, 480.dp) * PAN_SCENE_RATIO - bottom
        when {
            maxWidth >= 600.dp -> Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Box(Modifier.weight(1f).align(Alignment.CenterVertically).padding(bottom = bottom), contentAlignment = Alignment.Center) { scene(Modifier.widthIn(max = 640.dp)) }
                Column(Modifier.weight(1f).align(Alignment.CenterVertically), verticalArrangement = gap) {
                    tabs()
                    Column(Modifier.verticalScroll(scroll).padding(bottom = bottom + 16.dp), verticalArrangement = gap) { tiles() }
                }
            }
            // the pan stays in sight while the food scrolls
            room >= 220.dp -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                scene(Modifier.widthIn(max = 480.dp))
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp), verticalArrangement = gap) {
                    tabs()
                    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(bottom = bottom + 16.dp), verticalArrangement = gap) { tiles() }
                }
            }
            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                scene(Modifier.widthIn(max = 480.dp))
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottom + 16.dp), verticalArrangement = gap) {
                    tabs()
                    tiles()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FoodTile(food: Food, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val colors = MaterialTheme.colorScheme
    val corner by animateDpAsState(if (selected) 38.dp else 18.dp, motion.fastSpatialSpec(), label = "corner")
    val container by animateColorAsState(if (selected) colors.secondaryContainer else colors.surfaceContainer, motion.fastEffectsSpec(), label = "container")
    val content by animateColorAsState(if (selected) colors.onSecondaryContainer else colors.onSurface, motion.fastEffectsSpec(), label = "content")
    Surface(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = modifier.semantics { role = Role.Checkbox },
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = container,
        contentColor = content,
    ) {
        Column(
            Modifier.heightIn(min = 92.dp).padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Image(painterResource(food.image), contentDescription = null, Modifier.size(52.dp))
            FittingText(stringResource(food.label), MaterialTheme.typography.labelMedium)
        }
    }
}
