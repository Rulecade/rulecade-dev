package io.github.rulecade.ui.license

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import io.github.rulecade.R
import io.github.rulecade.quiz.License
import kotlin.math.hypot

// Safety signs from Annex 6 of the Road Traffic Act Enforcement Rule (amended 2024-11-14).
// Shapes and symbols follow the annex drawings; the annex leaves panel colors to the police
// standard, so they were matched against published images of the same designs.
enum class RoadSign(val number: Int) {
    Crossroads(101),
    Children(133),
    SpeedLimit(224),
    Crosswalk(322)
}

val License.sign: RoadSign
    get() = when (this) {
        License.Highway -> RoadSign.SpeedLimit
        License.Intersection -> RoadSign.Crossroads
        License.SchoolZone -> RoadSign.Children
        License.City -> RoadSign.Crosswalk
    }

private object SignColors {
    val caution = Color(0xFFF9A70C)
    val red = Color(0xFFD21D24)
    val blue = Color(0xFF1E50A3)
    val edge = Color.Black
    val white = Color.White
    val symbol = Color.Black
}

// Highway course questions use the 100 km/h limit of motorways with two or more lanes.
private const val HIGHWAY_LIMIT = "100"

@Composable
fun RoadSignImage(sign: RoadSign, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val crosswalkText = stringResource(R.string.sign_crosswalk_text)
    Canvas(modifier) {
        when (sign) {
            RoadSign.Crossroads -> {
                cautionTriangle()
                crossroads()
            }
            RoadSign.Children -> {
                cautionTriangle()
                children()
            }
            RoadSign.SpeedLimit -> {
                speedLimitCircle()
                val text = measurer.measure(
                    HIGHWAY_LIMIT,
                    TextStyle(
                        fontSize = (size.minDimension * 0.30f).toSp(),
                        fontWeight = FontWeight.Black
                    )
                )
                drawText(
                    text,
                    SignColors.symbol,
                    center - Offset(text.size.width / 2f, text.size.height / 2f)
                )
            }
            RoadSign.Crosswalk -> {
                crosswalkPentagon()
                crosswalk()
                val text = measurer.measure(
                    crosswalkText,
                    TextStyle(fontSize = (size.width * 0.13f).toSp(), fontWeight = FontWeight.Bold)
                )
                val box = pentagonBox()
                drawText(
                    text,
                    SignColors.white,
                    Offset(
                        box.left + (box.width - text.size.width) / 2f,
                        box.top + box.height * 0.80f - text.size.height / 2f
                    )
                )
            }
        }
    }
}

// Rounded polygon through the given corners.
private fun roundedPolygon(points: List<Offset>, radius: Float) = Path().apply {
    val n = points.size
    for (i in 0 until n) {
        val prev = points[(i + n - 1) % n]
        val corner = points[i]
        val next = points[(i + 1) % n]
        val inStart = towards(corner, prev, radius)
        val outEnd = towards(corner, next, radius)
        if (i == 0) moveTo(inStart.x, inStart.y) else lineTo(inStart.x, inStart.y)
        quadraticTo(corner.x, corner.y, outEnd.x, outEnd.y)
    }
    close()
}

private fun towards(from: Offset, to: Offset, distance: Float): Offset {
    val length = hypot(to.x - from.x, to.y - from.y)
    return from + (to - from) * (distance / length)
}

// Moves every edge of a convex, clockwise polygon inwards by [d].
private fun inset(points: List<Offset>, d: Float): List<Offset> {
    val n = points.size
    val lines = (0 until n).map { i ->
        val a = points[i]
        val b = points[(i + 1) % n]
        val len = hypot(b.x - a.x, b.y - a.y)
        val normal = Offset(-(b.y - a.y) / len, (b.x - a.x) / len)
        a + normal * d to b + normal * d
    }
    return (0 until n).map { i -> intersect(lines[(i + n - 1) % n], lines[i]) }
}

private fun intersect(l1: Pair<Offset, Offset>, l2: Pair<Offset, Offset>): Offset {
    val (p, p2) = l1
    val (q, q2) = l2
    val r = p2 - p
    val s = q2 - q
    val denominator = r.x * s.y - r.y * s.x
    val t = ((q.x - p.x) * s.y - (q.y - p.y) * s.x) / denominator
    return p + r * t
}

private fun DrawScope.layers(
    outline: List<Offset>,
    bands: List<Pair<Float, Color>>,
    corner: Float
) {
    bands.forEach { (depth, color) ->
        val shape = if (depth == 0f) outline else inset(outline, depth)
        drawPath(roundedPolygon(shape, corner * (1f - depth / size.minDimension)), color)
    }
}

private fun DrawScope.triangle(): List<Offset> {
    val w = size.width
    val h = w * 0.866f
    val top = (size.height - h) / 2f
    return listOf(Offset(w / 2f, top), Offset(w, top + h), Offset(0f, top + h))
}

private fun DrawScope.cautionTriangle() {
    val w = size.width
    layers(
        triangle(),
        listOf(
            0f to SignColors.edge,
            w * 0.006f to SignColors.white,
            w * 0.018f to SignColors.red,
            w * 0.105f to SignColors.caution
        ),
        corner = w * 0.07f
    )
}

private fun DrawScope.symbolOrigin(): Pair<Offset, Float> {
    val t = triangle()
    val h = t[1].y - t[0].y
    return Offset(size.width / 2f, t[0].y + h * 0.64f) to size.width
}

private fun DrawScope.crossroads() {
    val (c, w) = symbolOrigin()
    val arm = w * 0.29f
    val bar = w * 0.089f
    drawRect(SignColors.symbol, Offset(c.x - arm / 2f, c.y - bar / 2f), Size(arm, bar))
    drawRect(SignColors.symbol, Offset(c.x - bar / 2f, c.y - arm * 0.54f), Size(bar, arm * 1.08f))
}

// An adult in a skirt and a child walking hand in hand, as in the annex drawing.
private fun DrawScope.children() {
    val (c, w) = symbolOrigin()
    val u = w / 100f
    val ink = SignColors.symbol
    fun p(x: Float, y: Float) = Offset(c.x + x * u, c.y + y * u)
    // Adult
    drawCircle(ink, 4.2f * u, p(-9f, -19f))
    drawPath(
        Path().apply {
            moveTo(p(-13f, -14f).x, p(-13f, -14f).y)
            lineTo(p(-5f, -14f).x, p(-5f, -14f).y)
            lineTo(p(-1f, 4f).x, p(-1f, 4f).y)
            lineTo(p(-17f, 4f).x, p(-17f, 4f).y)
            close()
        },
        ink
    )
    drawLine(ink, p(-12f, 3f), p(-15f, 17f), 2.6f * u)
    drawLine(ink, p(-6f, 3f), p(-3f, 17f), 2.6f * u)
    drawLine(ink, p(-13f, -11f), p(-21f, -4f), 2.2f * u)
    // Joined hands
    drawLine(ink, p(-5f, -11f), p(3f, -4f), 2.2f * u)
    // Child
    drawCircle(ink, 3.4f * u, p(9f, -10f))
    drawPath(
        Path().apply {
            moveTo(p(5.5f, -6f).x, p(5.5f, -6f).y)
            lineTo(p(12.5f, -6f).x, p(12.5f, -6f).y)
            lineTo(p(12f, 6f).x, p(12f, 6f).y)
            lineTo(p(6f, 6f).x, p(6f, 6f).y)
            close()
        },
        ink
    )
    drawLine(ink, p(7f, 5f), p(5f, 17f), 2.4f * u)
    drawLine(ink, p(11f, 5f), p(13f, 17f), 2.4f * u)
    drawLine(ink, p(6f, -4f), p(3f, -4f), 2.2f * u)
    drawLine(ink, p(12f, -4f), p(16f, 2f), 2.0f * u)
}

private fun DrawScope.speedLimitCircle() {
    val r = size.minDimension / 2f
    drawCircle(SignColors.edge, r, center)
    drawCircle(SignColors.white, r * 300f / 302f, center)
    drawCircle(SignColors.red, r * 290f / 302f, center)
    drawCircle(SignColors.white, r * 220f / 302f, center)
}

private fun DrawScope.pentagonBox(): Rect {
    val h = size.height
    val w = h / 1.14f
    val left = (size.width - w) / 2f
    return Rect(left, 0f, left + w, h)
}

private fun DrawScope.crosswalkPentagon() {
    val b = pentagonBox()
    val shoulder = b.top + b.height * 0.735f
    val outline = listOf(
        Offset(b.center.x, b.top),
        Offset(b.right, shoulder),
        Offset(b.right, b.bottom),
        Offset(b.left, b.bottom),
        Offset(b.left, shoulder)
    )
    layers(
        outline,
        listOf(
            0f to SignColors.edge,
            b.width * 0.008f to SignColors.white,
            b.width * 0.04f to SignColors.blue
        ),
        corner = b.width * 0.05f
    )
}

private fun DrawScope.crosswalk() {
    val b = pentagonBox()
    val u = b.width / 100f
    val ink = SignColors.white
    fun p(x: Float, y: Float) = Offset(b.left + x * u, b.top + y * u)
    // Zebra stripes
    for (i in 0 until 4) {
        val x = 20f + i * 16f
        drawPath(
            Path().apply {
                moveTo(p(x + 3f, 74f).x, p(x + 3f, 74f).y)
                lineTo(p(x + 12f, 74f).x, p(x + 12f, 74f).y)
                lineTo(p(x + 10f, 82f).x, p(x + 10f, 82f).y)
                lineTo(p(x, 82f).x, p(x, 82f).y)
                close()
            },
            ink
        )
    }
    // Pedestrian walking right
    drawCircle(ink, 4.6f * u, p(52f, 25f))
    drawLine(ink, p(51f, 31f), p(49f, 52f), 6.4f * u)
    drawLine(ink, p(49f, 51f), p(40f, 72f), 3.6f * u)
    drawLine(ink, p(50f, 51f), p(60f, 64f), 3.6f * u)
    drawLine(ink, p(60f, 64f), p(66f, 72f), 3.6f * u)
    drawLine(ink, p(51f, 34f), p(40f, 44f), 2.8f * u)
    drawLine(ink, p(51f, 34f), p(60f, 44f), 2.8f * u)
}
