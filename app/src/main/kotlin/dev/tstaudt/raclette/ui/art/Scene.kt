package dev.tstaudt.raclette.ui.art

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.PI
import kotlin.math.sin

/** Path in the units of the design, see design/app-design.dc.html. */
internal fun svgPath(data: String): Path = PathParser().parsePathString(data).toPath()

/** Draws in design units: a scene [width] units wide fills the canvas. */
internal inline fun DrawScope.inUnits(width: Float, crossinline draw: DrawScope.() -> Unit) =
    scale(size.width / width, Offset.Zero) { draw() }

/**
 * A drawing as a bitmap, [width] at its largest. The scenes draw the same few pictures in many sizes in every frame,
 * and a vector painter would render itself again for each size.
 */
@Composable
internal fun picture(@DrawableRes id: Int, width: Dp = 96.dp): Painter {
    val context = LocalContext.current
    val density = LocalDensity.current
    return remember(id, density) {
        val drawable = checkNotNull(ContextCompat.getDrawable(context, id))
        val w = with(density) { width.roundToPx() }
        BitmapPainter(drawable.toBitmap(w, w * drawable.intrinsicHeight / drawable.intrinsicWidth).asImageBitmap(), filterQuality = FilterQuality.Medium)
    }
}

/** Half a wave for the part of [t] between [from] and [to]: up and down again, and still outside of it. */
internal fun hop(t: Float, from: Float = 0f, to: Float = 1f) = sin(((t - from) / (to - from)).coerceIn(0f, 1f) * PI.toFloat())

/** Draws a picture of [side] units around a centre point. */
internal fun DrawScope.drawFood(
    image: Painter,
    center: Offset,
    side: Float,
    rotation: Float = 0f,
    flip: Boolean = false,
    zoom: Float = 1f,
    alpha: Float = 1f,
) = withTransform({
    translate(center.x - side / 2, center.y - side / 2)
    val pivot = Offset(side / 2, side / 2)
    rotate(rotation, pivot)
    scale(if (flip) -zoom else zoom, zoom, pivot)
}) {
    with(image) { draw(Size(side, side), alpha) }
}

internal fun DrawScope.ellipse(color: Color, cx: Float, cy: Float, rx: Float, ry: Float) =
    drawOval(color, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))

internal fun DrawScope.shifted(dy: Float, draw: DrawScope.() -> Unit) = translate(0f, dy, draw)
