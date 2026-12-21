package dev.tstaudt.raclette.ui.art

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import dev.tstaudt.raclette.R
import dev.tstaudt.raclette.model.RaclettePlan
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val WIDTH = 358f
private const val HEIGHT = 276f
private const val SEATS = RaclettePlan.MAX_PEOPLE
private const val FLAT = 0.64f
private const val TURN = (2 * PI).toFloat()

private val Shade = Color(0xFF2B0F1B).copy(alpha = 0.25f)
private val Grain = Color(0xFF5A3010).copy(alpha = 0.18f)
private val GlowBrush = Brush.radialGradient(listOf(Color(0xFFFF8A3C), Color(0x00FF8A3C)), Offset(85f, 92f), 112f)
internal val AdultPlate = Color(0xFF8E1B4D)
internal val ChildPlate = Color(0xFF3D6FA3)
internal val VegetarianPlate = Color(0xFF2F7D5B)

private val Middle = Offset(179f, 132f)
private val Gooey = CubicBezierEasing(0.2f, 1.4f, 0.4f, 1f)

/** The line the plates stand on, before it is seen at an angle: round, or with [long] = 1 around a long table. */
private class Ring(long: Float) {
    private val corner = lerp(128f, 44f, long)
    private val dx = lerp(138f, 151f, long) - corner
    private val dy = lerp(128f, 102f, long) - corner
    private val arc = corner * TURN / 4
    val length = 4 * (dx + dy + arc)

    /** Clockwise from the middle of the far side, [part] of the way around. */
    fun at(part: Float): Offset {
        var d = part.mod(1f) * length
        fun bend(x: Float, y: Float, quarter: Int): Offset {
            val a = (quarter - 1) * TURN / 4 + d / corner
            return Offset(x + corner * cos(a), y + corner * sin(a))
        }
        val flat = when {
            d < dx -> Offset(d, -dy - corner)
            run { d -= dx; d < arc } -> bend(dx, -dy, 0)
            run { d -= arc; d < 2 * dy } -> Offset(dx + corner, d - dy)
            run { d -= 2 * dy; d < arc } -> bend(dx, dy, 1)
            run { d -= arc; d < 2 * dx } -> Offset(dx - d, dy + corner)
            run { d -= 2 * dx; d < arc } -> bend(-dx, dy, 2)
            run { d -= arc; d < 2 * dy } -> Offset(-dx - corner, dy - d)
            run { d -= 2 * dy; d < arc } -> bend(-dx, -dy, 3)
            else -> Offset(d - arc - dx, -dy - corner)
        }
        return Middle + Offset(flat.x, flat.y * FLAT)
    }
}

private class Grill(val x: State<Float>, val scale: State<Float>, val shown: State<Float>) {
    /** Where the pans come from. */
    val front get() = Offset(x.value, 133 + 27 * scale.value)
}

private class Seat(
    private val long: State<Float>,
    private val place: State<Float>,
    val radius: State<Float>,
    val rim: State<Color>,
    val broccoli: State<Float>,
    /** Bigger for the very hungry ones. */
    val panSize: State<Float>,
    /** The plate pops up, the pan comes over from the grill, then its cheese melts. */
    val plate: State<Float>,
    val served: State<Float>,
    val melted: State<Float>,
    /** Back to the grill with the pan, and here again with fresh cheese. */
    val refill: suspend () -> Unit,
) {
    val position get() = Ring(long.value).at(place.value)
}

/** [meat] gives way to something else when only vegetarians come: true for the meat, false for its stand-in. */
private class Sizzling(val image: Painter, val center: Offset, val side: Float, val meat: Boolean? = null)

/**
 * The raclette table with a plate and a little pan per guest: small ones for children, green ones for vegetarians.
 * More than one grill needs a long table instead of the round one, and a grill for few guests is smaller.
 * Every new guest is served from the grill, and now and then somebody shakes their pan.
 * A tap on a guest brings them another pan, a tap elsewhere sends a wave around the table.
 */
@Composable
fun TableScene(adults: Int, children: Int, vegetarians: Int, hungry: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.table_description)
    val wood = if (isSystemInDarkTheme()) Color(0xFF8A5A34) else Color(0xFFD9A86C)
    val grill = picture(R.drawable.grill, 160.dp)
    val pan = picture(R.drawable.food_minipan, 64.dp)
    val cheese = picture(R.drawable.food_minicheese, 64.dp)
    val broccoli = picture(R.drawable.food_broccoli, 64.dp)
    val onGrill = listOf(
        Sizzling(picture(R.drawable.food_mushroom, 64.dp), Offset(38f, 26f), 35f),
        Sizzling(picture(R.drawable.food_tomato, 64.dp), Offset(98f, 22f), 33f),
        Sizzling(picture(R.drawable.food_bacon, 64.dp), Offset(68f, 30f), 38f, meat = true),
        Sizzling(picture(R.drawable.food_onion, 64.dp), Offset(68f, 30f), 34f, meat = false),
        Sizzling(picture(R.drawable.food_pepper, 64.dp), Offset(128f, 34f), 36f),
        Sizzling(picture(R.drawable.food_shrimp, 64.dp), Offset(46f, 45f), 30f, meat = true),
        Sizzling(picture(R.drawable.food_broccoli, 64.dp), Offset(46f, 45f), 30f, meat = false),
        Sizzling(picture(R.drawable.food_corn, 64.dp), Offset(100f, 44f), 29f),
    )

    val people = adults + children
    val long = animateFloatAsState(if (people > RaclettePlan.PEOPLE_PER_GRILL) 1f else 0f, spring(0.75f, Spring.StiffnessLow), label = "long table")
    val seats = List(SEATS) { i -> key(i) { seat(i, adults, children, vegetarians, hungry, long) } }
    val grillCount = RaclettePlan.grillsFor(people)
    val grills = List(RaclettePlan.grillsFor(SEATS)) { i -> key(i) { grill(i, grillCount, people) } }
    val meatless by animateFloatAsState(if (vegetarians == people) 1f else 0f, spring(0.6f, Spring.StiffnessLow), label = "meatless")
    val fire = rememberInfiniteTransition(label = "fire")
    val sizzle by fire.animateFloat(0f, TURN, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "sizzle")
    val glow = fire.animateFloat(0.35f, 0.8f, infiniteRepeatable(tween(1300, easing = EaseInOut), RepeatMode.Reverse), label = "glow")
    val steam = fire.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "steam")

    // somebody shakes a pan, never the same one twice in a row
    val currentPeople by rememberUpdatedState(people)
    var shaker by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2200)
            shaker = (shaker + 1 + currentPeople / 3) % currentPeople
            shake.snapTo(0f)
            shake.animateTo(1f, tween(800, easing = EaseInOut))
        }
    }

    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val wave = remember { Animatable(0f) }
    val currentSeats by rememberUpdatedState(seats)
    val startWave = {
        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        scope.launch {
            wave.snapTo(0f)
            wave.animateTo(1f, tween(1800, easing = LinearEasing))
        }
    }
    val roundLabel = stringResource(R.string.another_round)

    fun DrawScope.drawSeats(front: Boolean) {
        val fronts = grills.take(grillCount).map { it.front }
        seats.forEachIndexed { i, seat ->
            if (seat.position.y >= Middle.y + 0.5f == front) {
                val inWave = ((wave.value * (people + 5) - i) / 5).coerceIn(0f, 1f)
                drawSeat(seat, fronts, pan, cheese, broccoli, if (inWave > 0f && inWave < 1f) inWave else if (i == shaker) shake.value else 0f)
            }
        }
    }

    // three layers, because the grills never rest and the table and its guests mostly do
    Box(
        modifier.fillMaxWidth().aspectRatio(WIDTH / HEIGHT).semantics {
            contentDescription = description
            role = Role.Image
            onClick(roundLabel) { startWave(); true }
        }.pointerInput(Unit) {
            detectTapGestures { tap ->
                val at = tap * (WIDTH / size.width)
                val guest = currentSeats.take(currentPeople).minBy { (at - it.position).getDistance() }
                if ((at - guest.position).getDistance() < guest.radius.value.coerceAtLeast(20f) * 1.15f) {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    scope.launch { guest.refill() }
                } else startWave()
            }
        },
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            inUnits(WIDTH) {
                drawTable(wood, long.value)
                drawSeats(front = false)
            }
        }
        Canvas(Modifier.fillMaxSize().graphicsLayer()) {
            inUnits(WIDTH) {
                grills.forEachIndexed { g, place ->
                    val size = place.scale.value * place.shown.value
                    if (size > 0.01f) withTransform({
                        translate(place.x.value - 85 * size, 133 - 61 * size)
                        scale(size, size, Offset.Zero)
                    }) {
                        drawOval(GlowBrush, Offset(-27f, 44f), Size(224f, 96f), alpha = glow.value)
                        with(grill) { draw(Size(170f, 122f)) }
                        onGrill.forEachIndexed { i, food ->
                            val beat = sin(sizzle + i * 1.7f + g)
                            val zoom = when (food.meat) { null -> 1f; true -> 1 - meatless; false -> meatless }
                            if (zoom > 0.01f) drawFood(food.image, food.center + Offset(0f, beat * 0.9f - 13 * hop(wave.value, i * 0.05f, 0.4f + i * 0.05f)), food.side, rotation = sin(sizzle + i * 2.3f + g) * 3.5f, zoom = zoom)
                        }
                        repeat(3) { i -> drawSteam((steam.value + i / 3f + g * 0.4f) % 1f, 51f + 34f * i) }
                    }
                }
            }
        }
        Canvas(Modifier.fillMaxSize().graphicsLayer()) { inUnits(WIDTH) { drawSeats(front = true) } }
    }
}

private val LongRing = Ring(1f)

/** One of [count] grills in a row in the middle of the table. */
@Composable
private fun grill(i: Int, count: Int, people: Int): Grill {
    val row = count.coerceAtLeast(i + 1)
    val scale = when (row) {
        1 -> if (people <= 2) 0.7f else if (people <= 4) 0.85f else 1f
        2 -> 0.7f
        3 -> 0.47f
        else -> 0.36f
    }
    val slide = spring<Float>(0.65f, Spring.StiffnessLow)
    return Grill(
        x = animateFloatAsState(Middle.x + (i - (row - 1) / 2f) * (170 * scale + 7), slide, label = "grill x"),
        scale = animateFloatAsState(scale, slide, label = "grill scale"),
        shown = animateFloatAsState(if (i < count) 1f else 0f, slide, label = "grill shown"),
    )
}

/** Stays in the composition when its guest leaves, so the plate can go away gently. */
@Composable
private fun seat(i: Int, adults: Int, children: Int, vegetarians: Int, hungry: Int, long: State<Float>): Seat {
    val people = adults + children
    val taken = i < people
    val places = people.coerceAtLeast(i + 1)
    val full = if (people > RaclettePlan.PEOPLE_PER_GRILL) (LongRing.length / places * 0.43f).coerceAtMost(20f) else 28f
    val slide = spring<Float>(0.7f, Spring.StiffnessLow)

    val plate = remember { Animatable(0f) }
    val served = remember { Animatable(0f) }
    val melted = remember { Animatable(0f) }
    val opening = remember { booleanArrayOf(true) }
    LaunchedEffect(taken) {
        if (taken) {
            // when the sheet opens, the guests arrive one after the other
            if (opening[0]) delay(250L + i * (1200L / people).coerceAtMost(80L))
            plate.animateTo(1f, spring(0.55f, 700f, 0.02f))
            served.animateTo(1f, tween(520, easing = EaseInOut))
            melted.animateTo(1f, tween(600, easing = Gooey))
        } else {
            plate.animateTo(0f, tween(220))
            served.snapTo(0f)
            melted.snapTo(0f)
        }
        opening[0] = false
    }
    return Seat(
        long = long,
        place = animateFloatAsState((i + 0.5f) / places, slide, label = "place"),
        radius = animateFloatAsState(if (i >= adults) full * 0.82f else full, slide, label = "radius"),
        rim = animateColorAsState(if (i < vegetarians) VegetarianPlate else if (i >= adults) ChildPlate else AdultPlate, label = "rim"),
        broccoli = animateFloatAsState(if (i < vegetarians) 1f else 0f, spring(0.5f, Spring.StiffnessMediumLow), label = "broccoli"),
        panSize = animateFloatAsState(if (i in adults - hungry until adults) 1.25f else 1f, spring(0.4f, Spring.StiffnessMediumLow), label = "pan size"),
        plate = plate.asState(), served = served.asState(), melted = melted.asState(),
        refill = {
            melted.animateTo(0f, tween(180))
            served.animateTo(0f, tween(420, easing = EaseInOut))
            served.animateTo(1f, tween(520, easing = EaseInOut))
            melted.animateTo(1f, tween(600, easing = Gooey))
        },
    )
}

/** An ellipse that turns into a rectangle with round corners. */
private fun DrawScope.drawTable(wood: Color, long: Float) {
    val rx = 178f
    val ry = lerp(116f, 102f, long)
    fun top(color: Color, down: Float, inset: Float, style: DrawStyle = Fill) = drawRoundRect(
        color, Offset(Middle.x - rx + inset, Middle.y - ry + inset * 0.8f + down), Size(2 * rx - 2 * inset, 2 * ry - 1.6f * inset),
        CornerRadius(lerp(rx, 66f, long) - inset, lerp(ry, 44f, long) - inset * 0.8f), style,
    )
    top(Color(0xFF7A4B26), 20f, 0f)
    top(wood, 0f, 0f)
    top(Color.White.copy(alpha = 0.25f), 0f, 10f, Stroke(3f))
    listOf(40f to 92f, 250f to 70f, 60f to 196f, 236f to 210f).forEach { (x, y) ->
        drawLine(Grain, Offset(x, y), Offset(x + 55, y), 4f, StrokeCap.Round)
    }
}

private val Wisp = svgPath("M0 0C-9 -10 9 -18 0 -32")

private fun DrawScope.drawSteam(t: Float, x: Float) = translate(x + sin(t * TURN) * 2, 20f - 34 * t) {
    drawPath(Wisp, Color.White.copy(alpha = 0.75f * sin(t * PI.toFloat())), style = Stroke(4.5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawSeat(seat: Seat, fronts: List<Offset>, pan: Painter, cheese: Painter, broccoli: Painter, shake: Float) {
    val r = seat.radius.value * seat.plate.value
    if (r < 0.5f) return
    val (x, y) = seat.position
    val rim = seat.rim.value
    ellipse(Shade, x + r * 0.08f, y + r * 0.27f, r, r * 0.6f)
    ellipse(rim, x, y + r * 0.13f, r, r * 0.64f)
    ellipse(Color.Black.copy(alpha = 0.3f), x, y + r * 0.13f, r, r * 0.64f)
    ellipse(rim, x, y, r, r * 0.64f)
    ellipse(Color.White, x, y, r * 0.74f, r * 0.44f)

    val served = seat.served.value
    if (served == 0f) return
    // from the grill in a little arc, and up again when its owner shakes it
    val lift = sin(served * PI.toFloat()) * 26 + sin(shake * PI.toFloat()) * r * 0.45f
    val grill = fronts.minBy { abs(it.x - x) }
    val from = grill + (Offset(x, y) - grill) * served
    val center = Offset(from.x + r * 0.12f, from.y - r * 0.2f - lift)
    val side = r * 1.9f * seat.panSize.value * (0.6f + 0.4f * served)
    val tilt = sin(shake * TURN * 1.5f) * 9f
    if (lift > 0.5f) ellipse(Shade, from.x + r * 0.1f, from.y, r * 0.6f, r * 0.3f)
    drawFood(pan, center, side, tilt)
    if (seat.melted.value > 0f) drawFood(cheese, center, side, tilt, zoom = seat.melted.value)
    val topping = seat.broccoli.value * seat.melted.value
    if (topping > 0.01f) drawFood(broccoli, center + Offset(-r * 0.28f, -r * 0.3f), side * 0.4f, tilt, zoom = topping)
}
