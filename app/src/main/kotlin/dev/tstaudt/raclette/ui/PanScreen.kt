package dev.tstaudt.raclette.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animate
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import dev.tstaudt.raclette.model.Food
import dev.tstaudt.raclette.model.FoodTab
import dev.tstaudt.raclette.model.RaclettePlan
import dev.tstaudt.raclette.ui.art.PAN_SCENE_RATIO
import dev.tstaudt.raclette.ui.art.PanScene
import kotlin.math.roundToInt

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
    val currentScroll by rememberUpdatedState(scroll)
    val shrinking = remember { ShrinkingScene { currentScroll.maxValue > 0 } }
    val bottom = padding.calculateBottomPadding()
    val gap = Arrangement.spacedBy(8.dp)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sceneHeight = maxHeight - bottom
        val room = maxHeight - minOf(maxWidth, 480.dp) * PAN_SCENE_RATIO - bottom
        when {
            // no taller than the room above the list, or it would cover the top bar
            maxWidth >= 600.dp -> Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Box(Modifier.weight(1f).align(Alignment.CenterVertically).padding(bottom = bottom), contentAlignment = Alignment.Center) { scene(Modifier.widthIn(max = (sceneHeight / PAN_SCENE_RATIO).coerceIn(0.dp, 640.dp))) }
                Column(Modifier.weight(1f).align(Alignment.CenterVertically), verticalArrangement = gap) {
                    tabs()
                    Column(Modifier.verticalScroll(scroll).padding(bottom = bottom + 16.dp), verticalArrangement = gap) { tiles() }
                }
            }
            // the pan stays in sight while the food scrolls, and shrinks to make room for it
            room >= 220.dp -> Column(Modifier.fillMaxSize().nestedScroll(shrinking), horizontalAlignment = Alignment.CenterHorizontally) {
                scene(Modifier.shrink(shrinking).widthIn(max = 480.dp))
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

/** Scrolling down first shrinks the scene, then moves the list. Back at the top of the list, the scene grows again. */
private class ShrinkingScene(private val canScroll: () -> Boolean) : NestedScrollConnection {
    /** In pixels, set when the scene is measured. */
    var range = 0f
    var shrunk by mutableFloatStateOf(0f)
        private set

    override fun onPreScroll(available: Offset, source: NestedScrollSource) =
        if (available.y < 0 && (shrunk > 0 || canScroll())) shrinkBy(-available.y) else Offset.Zero

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) =
        if (available.y > 0) shrinkBy(-available.y) else Offset.Zero

    /** Does not stop half way. */
    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        if (shrunk > 0 && shrunk < range) animate(shrunk, if (shrunk > range / 2) range else 0f) { value, _ -> shrunk = value }
        return Velocity.Zero
    }

    private fun shrinkBy(pixels: Float): Offset {
        val before = shrunk
        shrunk = (before + pixels).coerceIn(0f, range)
        return Offset(0f, before - shrunk)
    }
}

/** Only scales the finished picture, so nothing in it has to be measured or drawn again. */
private fun Modifier.shrink(scene: ShrinkingScene) = layout { measurable, constraints ->
    val full = measurable.measure(constraints)
    scene.range = full.height * (1 - SMALLEST_SCENE)
    val height = full.height - scene.shrunk.coerceAtMost(scene.range)
    layout(full.width, height.roundToInt()) {
        full.placeWithLayer(0, 0) {
            scaleX = height / full.height
            scaleY = scaleX
            transformOrigin = TransformOrigin(0.5f, 0f)
        }
    }
}

private const val SMALLEST_SCENE = 0.55f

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
