package dev.tstaudt.raclette.ui.art

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.tstaudt.raclette.R
import dev.tstaudt.raclette.model.Food
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val WIDTH = 390f
private const val HEIGHT = 330f
internal const val PAN_SCENE_RATIO = HEIGHT / WIDTH

/** A spot inside the pan: u runs along the handle, v towards the viewer. */
private class Spot(val u: Float, val v: Float, val rotation: Float, val flip: Boolean) {
    val center = Offset(160 + 0.94f * u - 0.34f * v, 138 + 0.62f * (0.34f * u + 0.94f * v))
}

private fun spots(vararg values: Triple<Int, Int, Int>) =
    values.mapIndexed { i, (u, v, r) -> Spot(u.toFloat(), v.toFloat(), r.toFloat(), i % 2 == 1) }

private val UnderCheese = spots(
    Triple(-62, -62, -8), Triple(-16, -66, 10), Triple(30, -62, -6), Triple(70, -54, 8), Triple(-76, -22, 12), Triple(-32, -24, -10),
    Triple(14, -20, 6), Triple(58, -14, -12), Triple(84, -14, 8), Triple(-74, 22, -6), Triple(-28, 20, 10), Triple(20, 24, -8),
    Triple(64, 28, 12), Triple(-50, 60, 6), Triple(0, 62, -10), Triple(44, 62, 8), Triple(78, 54, -6),
)
private val OnTop = spots(
    Triple(66, -34, -10), Triple(-26, -34, 8), Triple(36, 12, 10), Triple(70, 32, -8), Triple(-44, 30, -12), Triple(34, 56, 6),
)

/** What stands beside the pan: centre, size and rotation. */
private class Beside(val x: Float, val y: Float, val size: Float, val rotation: Float)

private val BesidePan = mapOf(
    Food.Salad to listOf(Beside(222f, 40f, 74f, 0f)),
    Food.Bread to listOf(Beside(110f, 38f, 76f, 8f), Beside(64f, 64f, 84f, -10f)),
    Food.Gherkins to listOf(Beside(301f, 61f, 78f, 6f), Beside(340f, 88f, 76f, -14f)),
    Food.PearlOnions to listOf(Beside(42f, 252f, 68f, 0f), Beside(72f, 286f, 64f, 12f)),
    Food.HerbQuark to listOf(Beside(182f, 284f, 88f, 0f)),
    Food.Potatoes to listOf(Beside(329f, 241f, 74f, 8f), Beside(277f, 267f, 78f, -8f), Beside(333f, 285f, 78f, 4f)),
    Food.GarlicSauce to listOf(Beside(246f, 299f, 56f, 0f)),
    Food.Cranberries to listOf(Beside(23f, 128f, 50f, 0f)),
    Food.CocktailSauce to listOf(Beside(23f, 184f, 54f, 0f)),
    Food.SmokyBbq to listOf(Beside(166f, 28f, 48f, -6f)),
    Food.HoneyBbq to listOf(Beside(150f, 305f, 48f, 6f)),
    Food.ChilliBbq to listOf(Beside(368f, 146f, 46f, 5f)),
)

private class Melt(val color: Color, val edge: Color)

private fun meltOf(cheese: Food) = when (cheese) {
    Food.Smoked -> Melt(Color(0xFFE8A040), Color(0xFFA9621C))
    Food.Mozzarella -> Melt(Color(0xFFFFF6DF), Color(0xFFD3BB86))
    Food.Goat -> Melt(Color(0xFFF7EBCB), Color(0xFFD3BB86))
    Food.Blue -> Melt(Color(0xFFF5E9BE), Color(0xFFD3BB86))
    Food.Gouda -> Melt(Color(0xFFFFB53C), Color(0xFFC97A14))
    Food.Camembert -> Melt(Color(0xFFFFF9EC), Color(0xFFD3BB86))
    Food.Mountain -> Melt(Color(0xFFF2D27A), Color(0xFFC79A35))
    Food.Vegan -> Melt(Color(0xFFFFDF85), Color(0xFFD9A42E))
    else -> Melt(Color(0xFFFFC93C), Color(0xFFE09A12))
}

private val Shadow = Color(0xFF0A2A20)
private val Toasted = Color(0xFFB8651B).copy(alpha = 0.42f)
private val BlueVein = Color(0xFF40679B)

private object Art {
    /** Food may rise over the back rim, but not poke through the front one. */
    val inPan = svgPath("M46.0 0H274.0L274.0 126.4L273.2 132.2L270.8 137.8L242.9 185.6L238.9 190.9L233.5 195.7L226.9 199.8L219.2 203.2L210.7 205.6L201.6 207.2L192.2 207.7L182.9 207.2L173.8 205.7L81.6 185.0L73.1 182.6L65.4 179.2L58.7 175.1L53.3 170.4L49.3 165.1L46.9 159.4L46.0 153.6Z")
    val blob = svgPath("M-96-52C-96-86-70-92-54-92H48C76-92 78-70 62-58C46-46 74-28 62-10C52 6 28-6 24 12C18 40 24 66 8 74C-2 80-6 92-20 94H-60C-84 90-96 72-96 48Z")
    val blobShine = svgPath("M-76-44C-74-68-60-76-40-76H18M-78 34V-10M44-32L46-24M2 40L-2 56")
    val second = svgPath("M-24-84H34C50-84 60-72 50-60C40-50 56-34 44-24C32-14 18-34 4-28C-10-22-14-34-26-38C-44-44-42-84-24-84Z")
    val secondShine = svgPath("M-22-74H16")
    val veins = svgPath("M-66 8l12 8M-20-76l14-4M34-36l8 10M-44-52l10 8M-66 56l6 10M-8 6l12-4M4 60l-10 8")
    val drip = svgPath("M72 160C90 164 130 172 156 180C157 190 158 204 157 212C156 225 143 226 141 214C140 205 131 205 130 214C130 226 130 232 128 240C125 250 111 249 109 238C108 228 109 220 107 212C105 205 97 206 95 210C91 218 80 214 78 204C76 194 72 180 72 160Z")
    val dripEdge = svgPath("M157 200V212C156 225 143 226 141 214C140 205 131 205 130 214C130 226 130 232 128 240C125 250 111 249 109 238C108 228 109 220 107 212C105 205 97 206 95 210C91 218 80 214 78 204")
    val dripShine = svgPath("M117 214V234M148 196V208M86 190V202")
    val drop = svgPath("M119 236C122 243 125 246 125 250A6 6 0 0 1 113 250C113 246 116 243 119 236Z")
    val steam = svgPath("M22 52C12 40 32 32 22 14M60 48C50 36 70 26 60 8M98 52C88 40 108 32 98 14")
    val stage = Path().apply {
        for (i in 0..180) {
            val a = i / 180.0 * 2 * PI
            val r = 1 + 0.05 * cos(12 * a)
            val x = (195 + 178 * r * cos(a)).toFloat()
            val y = (165 + 152 * r * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/** From the plane of the pan to the screen, [dy] units lower. */
private fun panPlane(dy: Float) = Matrix().apply {
    this[0, 0] = 0.94f
    this[0, 1] = 0.2108f
    this[1, 0] = -0.34f
    this[1, 1] = 0.5828f
    this[3, 0] = 160f
    this[3, 1] = 140f + dy
}

private val PlaneLow = panPlane(-1f)
private val PlaneMid = panPlane(-4f)
private val PlaneTop = panPlane(-8f)

/** Overshoots a little, like something thick that settles. */
private val Gooey = CubicBezierEasing(0.2f, 1.25f, 0.4f, 1f)
private val Stretchy = CubicBezierEasing(0.3f, 1.35f, 0.5f, 1f)

/**
 * The raclette pan, filled with what was picked. New food falls in, and cheese melts: it spreads over the food, runs
 * over the front rim, stretches into drips, and one drop lands on the table. A tap tosses the pan, or makes the food
 * beside it hop. The steam rests while something else covers the scene.
 */
@Composable
fun PanScene(picks: List<Food>, covered: Boolean, modifier: Modifier = Modifier) {
    val cheeses = picks.filter { it.isCheese }
    val inPan = picks.filter { !it.isCheese && it !in BesidePan }
    val description =
        if (picks.isEmpty()) stringResource(R.string.pan_description_empty)
        else stringResource(R.string.pan_description, picks.map { stringResource(it.label) }.joinToString())

    val under = pieces(inPan, UnderCheese, offset = 0)
    val top = pieces(inPan, OnTop.take(inPan.size.coerceAtLeast(3)), offset = 1)
    val beside = BesidePan.keys.map { food ->
        key(food) {
            val shown = animateFloatAsState(if (food in picks) 1f else 0f, spring(0.55f, Spring.StiffnessMediumLow), label = "beside")
            Aside(food, BesidePan.getValue(food), picture(food.image, 104.dp), shown)
        }
    }
    val cheese = cheeseState(cheeses)

    val pan = picture(R.drawable.pan, 480.dp)
    val stage = MaterialTheme.colorScheme.tertiaryContainer

    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val toss = remember { Animatable(0f) }
    val jump = remember { Animatable(0f) }
    var jumping by remember { mutableStateOf<Food?>(null) }
    val currentPicks by rememberUpdatedState(picks)
    val tossPan = {
        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        scope.launch {
            toss.snapTo(0f)
            toss.animateTo(1f, tween(1000, easing = LinearEasing))
        }
    }
    val shakeLabel = stringResource(R.string.shake_pan)

    Box(modifier.fillMaxWidth().aspectRatio(WIDTH / HEIGHT)) {
        Canvas(
            // a layer of its own: it is drawn again only when something in the pan moves, not for the steam
            Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.semantics {
                contentDescription = description
                role = Role.Image
                onClick(shakeLabel) { tossPan(); true }
            }.pointerInput(Unit) {
                detectTapGestures { tap ->
                    val at = tap * (WIDTH / size.width)
                    val touched = currentPicks.firstOrNull { food ->
                        BesidePan[food].orEmpty().any { (at - Offset(it.x, it.y)).getDistance() < it.size * 0.45f }
                    }
                    if (touched == null) tossPan()
                    else {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        jumping = touched
                        scope.launch {
                            jump.snapTo(0f)
                            jump.animateTo(1f, tween(650, easing = LinearEasing))
                        }
                    }
                }
            },
        ) {
            inUnits(WIDTH) {
                drawPath(Art.stage, stage)
                beside.forEach { aside ->
                    val zoom = aside.shown.value
                    if (zoom > 0.01f) aside.places.forEachIndexed { i, it ->
                        val up = if (aside.food == jumping) hop(jump.value, i * 0.15f, 0.7f + i * 0.15f) else 0f
                        ellipse(Shadow.copy(alpha = 0.22f * zoom.coerceAtMost(1f)), it.x + 5, it.y + it.size * 0.27f, it.size * 0.42f, it.size * 0.15f)
                        drawFood(aside.image, Offset(it.x, it.y - up * 24), it.size, it.rotation + up * 10, zoom = zoom)
                    }
                }
                // the pan goes up with a wobble, and what lies on top flies a little higher and lands later
                val t = toss.value
                drawPuddle(cheese, t)
                withTransform({
                    translate(0f, -14 * hop(t, 0f, 0.5f))
                    rotate(5 * sin(t * 6 * PI.toFloat()) * (1 - t), Offset(164f, 150f))
                }) {
                    with(pan) { draw(Size(WIDTH, HEIGHT)) }
                    clipPath(Art.inPan) {
                        drawPieces(under, 66f, if (cheese.spread.value < 0.5f) t else 0f)
                        drawCheese(cheese)
                    }
                    drawDrips(cheese, t)
                    clipPath(Art.inPan) { drawPieces(top, 60f, t) }
                }
            }
        }
        Steam(cheese.steam, covered)
        if (cheeses.isEmpty() && inPan.isEmpty()) {
            Text(
                stringResource(R.string.pan_empty),
                Modifier.align(BiasAlignment(-0.22f, -0.1f)).fillMaxWidth(0.36f),
                color = Color(0xFFFFE3EB),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Moves as a layer, so nothing has to be drawn again while it rises. */
@Composable
private fun Steam(shown: State<Float>, covered: Boolean) {
    val visible by remember(shown) { derivedStateOf { shown.value > 0f } }
    if (!visible) return
    val rise = remember { Animatable(8f) }
    LaunchedEffect(covered) {
        // without animations every turn would end at once, and the steam would flicker
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        while (!covered) {
            rise.animateTo(-6f, tween(2400, easing = EaseInOut))
            rise.animateTo(8f, tween(2400, easing = EaseInOut))
        }
    }
    Canvas(
        Modifier.fillMaxSize().graphicsLayer {
            alpha = shown.value
            translationY = rise.value * size.width / WIDTH
        },
    ) {
        inUnits(WIDTH) {
            translate(122f, 2f) { drawPath(Art.steam, Color.White.copy(alpha = 0.8f), style = Stroke(6f, cap = StrokeCap.Round)) }
        }
    }
}

private class Aside(val food: Food, val places: List<Beside>, val image: Painter, val shown: State<Float>)

private class Piece(val spot: Spot, val image: Painter, val fall: State<Float>)

/** Shares the spots between the foods, back to front. A spot that gets another food lets it fall in from above. */
@Composable
private fun pieces(foods: List<Food>, spots: List<Spot>, offset: Int): List<Piece> {
    if (foods.isEmpty()) return emptyList()
    return spots.mapIndexed { i, spot ->
        key(i) {
            val food = foods[(i + offset) % foods.size]
            val fall = remember(food) { Animatable(0f) }
            LaunchedEffect(fall) {
                delay(i * 7 % 10 * 30L)
                fall.animateTo(1f, spring(0.55f, 260f))
            }
            Piece(spot, picture(food.image), fall.asState())
        }
    }.sortedBy { it.spot.center.y }
}

private fun DrawScope.drawPieces(pieces: List<Piece>, side: Float, toss: Float) = pieces.forEachIndexed { i, it ->
    val fall = it.fall.value
    if (fall > 0f) {
        val leap = hop(toss, 0.05f + i % 3 * 0.06f, 0.65f + i % 3 * 0.1f)
        val center = it.spot.center - Offset(0f, (1 - fall) * 70 + leap * (26 + i * 5 % 14))
        drawFood(it.image, center, side, it.spot.rotation + leap * (if (i % 2 == 0) 24 else -24), it.spot.flip, alpha = (fall * 3).coerceAtMost(1f))
    }
}

private class CheeseState(
    val color: State<Color>,
    val edge: State<Color>,
    val secondColor: State<Color>,
    val spread: State<Float>,
    val drip: State<Float>,
    val drop: State<Float>,
    val puddle: State<Float>,
    val steam: State<Float>,
    val second: State<Float>,
    val veins: State<Float>,
)

@Composable
private fun cheeseState(cheeses: List<Food>): CheeseState {
    val main = cheeses.firstOrNull()
    val second = cheeses.drop(1).firstOrNull { it != Food.Blue }
    // remembered, so the cheese keeps its colour while it pulls back
    var lastMain by remember { mutableStateOf(main ?: Food.Raclette) }
    var lastSecond by remember { mutableStateOf(second ?: Food.Goat) }
    LaunchedEffect(main, second) {
        if (main != null) lastMain = main
        if (second != null) lastSecond = second
    }
    val melt = meltOf(main ?: lastMain)

    val transition = updateTransition(main != null, label = "cheese")
    val spread = transition.animateFloat(
        { if (targetState) tween(900, easing = Gooey) else tween(450, 300, EaseIn) }, label = "spread",
    ) { if (it) 1f else 0f }
    val drip = transition.animateFloat(
        { if (targetState) tween(1500, 550, Stretchy) else tween(350, easing = EaseIn) }, label = "drip",
    ) { if (it) 1f else 0f }
    val drop = transition.animateFloat(
        { if (targetState) tween(750, 1950, LinearEasing) else tween(1) }, label = "drop",
    ) { if (it) 1f else 0f }
    val puddle = transition.animateFloat(
        { if (targetState) tween(400, 2600, Gooey) else tween(300) }, label = "puddle",
    ) { if (it) 1f else 0f }
    val steam = transition.animateFloat(
        { if (targetState) tween(1000, 1200) else tween(300) }, label = "steam",
    ) { if (it) 1f else 0f }

    return CheeseState(
        color = animateColorAsState(melt.color, tween(600), label = "color"),
        edge = animateColorAsState(melt.edge, tween(600), label = "edge"),
        secondColor = animateColorAsState(meltOf(second ?: lastSecond).color, tween(600), label = "second color"),
        spread = spread, drip = drip, drop = drop, puddle = puddle, steam = steam,
        second = animateFloatAsState(if (second != null) 1f else 0f, tween(if (second != null) 900 else 400, easing = if (second != null) Gooey else FastOutSlowInEasing), label = "second"),
        veins = animateFloatAsState(if (Food.Blue in cheeses) 1f else 0f, tween(700), label = "veins"),
    )
}

private fun DrawScope.drawCheese(state: CheeseState) {
    val spread = state.spread.value
    if (spread < 0.01f) return
    val color = state.color.value
    val edge = state.edge.value
    scale(spread, Offset(150f, 128f)) {
        withTransform({ transform(PlaneLow) }) { drawPath(Art.blob, edge) }
        withTransform({ transform(PlaneMid) }) { drawPath(Art.blob, edge) }
        withTransform({ transform(PlaneTop) }) {
            drawPath(Art.blob, color)
            drawPath(Art.blobShine, Color.White.copy(alpha = 0.65f), style = Stroke(7f, cap = StrokeCap.Round))
            val second = state.second.value
            if (second > 0.01f) scale(second, Offset(14f, -56f)) {
                drawPath(Art.second, state.secondColor.value)
                drawPath(Art.secondShine, Color.White.copy(alpha = 0.8f), style = Stroke(6f, cap = StrokeCap.Round))
            }
            ellipse(Toasted, -34f, -6f, 15f, 10f)
            ellipse(Toasted, 30f, -58f, 14f, 9f)
            ellipse(Toasted, -14f, -50f, 8f, 6f)
            ellipse(Toasted, -54f, 44f, 11f, 8f)
            ellipse(Toasted, 38f, -14f, 8f, 6f)
            val bubble = edge.copy(alpha = 0.55f)
            drawCircle(bubble, 6f, Offset(-2f, -22f))
            drawCircle(bubble, 7f, Offset(-60f, -28f))
            drawCircle(bubble, 6f, Offset(-22f, 36f))
            drawCircle(bubble, 4f, Offset(48f, -40f))
            drawCircle(bubble, 5f, Offset(-38f, 66f))
            val veins = state.veins.value
            if (veins > 0f) drawPath(Art.veins, BlueVein.copy(alpha = veins), style = Stroke(7f, cap = StrokeCap.Round))
        }
    }
}

/** The drop that falls when the cheese melts, and another one with every [toss]. */
private fun DrawScope.drawPuddle(state: CheeseState, toss: Float) {
    val color = state.color.value
    val edge = state.edge.value
    val puddle = state.puddle.value
    if (puddle > 0.01f) scale(puddle, Offset(119f, 293f)) {
        ellipse(edge, 119f, 294f, 15f, 6f)
        ellipse(color, 119f, 292f, 15f, 6f)
        ellipse(Color.White.copy(alpha = 0.6f), 113f, 290f, 4f, 1.4f)
    }
    val tossed = if (state.drip.value > 0.9f) ((toss - 0.4f) / 0.6f).coerceIn(0f, 1f) else 0f
    val drop = if (tossed > 0f) tossed else state.drop.value
    if (drop > 0f && drop < 1f) shifted(-6 + 8 * drop + 40 * drop * drop) {
        drawPath(Art.drop, color)
        drawPath(Art.drop, edge, style = Stroke(2f))
    }
}

private fun DrawScope.drawDrips(state: CheeseState, toss: Float) {
    val color = state.color.value
    val edge = state.edge.value
    val drip = state.drip.value * (1 + 0.22f * hop(toss, 0.1f, 0.9f))
    if (drip > 0.01f) scale(1f, drip, Offset(0f, 168f)) {
        drawPath(Art.drip, color)
        drawPath(Art.dripEdge, edge, style = Stroke(3.5f, cap = StrokeCap.Round))
        drawPath(Art.dripShine, Color.White.copy(alpha = 0.7f), style = Stroke(5f, cap = StrokeCap.Round))
    }
}
