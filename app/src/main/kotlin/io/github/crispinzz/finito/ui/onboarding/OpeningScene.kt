package io.github.crispinzz.finito.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.Palette
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.mix
import io.github.crispinzz.finito.ui.theme.phase
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin

/**
 * The whole product in one loop: videos rush by faster and faster, the dot drops, everything stops,
 * and the dot turns out to be the full stop of the sentence.
 */
@Composable
fun OpeningScene(modifier: Modifier = Modifier) {
    var time by remember { mutableFloatStateOf(0f) }
    val calm = Finito.calm
    LaunchedEffect(calm) {
        if (calm) { time = REST; return@LaunchedEffect }
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = ((it - start) / 1e9f) % LOOP }
    }
    val colors = Finito.colors
    val line = stringResource(R.string.open_line)
    val resources = LocalContext.current.resources
    val measurer = rememberTextMeasurer(cacheSize = 64)

    Canvas(modifier.clipToBounds().semantics { contentDescription = "$line." }) {
        val t = time
        videos(t, colors)
        edges(colors)
        counter(t, colors, measurer, resources.getString(R.string.open_count, count(t)))
        sentence(t, colors, measurer, line)
    }
}

private const val LOOP = 9f
private const val RUSH_END = 4.1f
private const val FALL = 3.75f
private const val LAND = 4.25f
private const val REST = 6.5f
private const val CLOSE = 8.2f

/** The feed comes from nowhere and goes nowhere. */
private fun DrawScope.edges(colors: Palette) {
    val depth = 72.dp.toPx()
    drawRect(Brush.verticalGradient(listOf(colors.paper, Color.Transparent), 0f, depth), size = Size(size.width, depth))
    drawRect(
        Brush.verticalGradient(listOf(Color.Transparent, colors.paper), size.height - depth, size.height),
        Offset(0f, size.height - depth), Size(size.width, depth),
    )
}

/** Loud on purpose. These colours exist nowhere else in the app. */
private val Loud = listOf(
    Color(0xFF7B2FF7), Color(0xFF00C2D1), Color(0xFFFFC400), Color(0xFFF72585), Color(0xFF17B26A), Color(0xFF2D6BFF),
)

/** Cards travelled: slow at first, then a blur, then the dot lands and they halt. */
private fun travelled(t: Float): Float {
    val rush = phase(t, 0f, RUSH_END).pow(2.6f) * 46f + phase(t, 0f, 1f) * 1.2f
    return rush + Motion.Out.transform(phase(t, RUSH_END, LAND + 0.35f)) * 1.6f
}

private fun count(t: Float) = 1 + (travelled(t) * 3).toInt()

private fun DrawScope.videos(t: Float, colors: Palette) {
    val gone = phase(t, LAND, LAND + 0.7f)
    if (gone == 1f) return
    val height = size.height * 0.52f
    val width = height * 0.62f
    val gap = 18.dp.toPx()
    val step = height + gap
    val at = travelled(t)
    val speed = (travelled(t + 0.016f) - at) / 0.016f
    // Speed closes the gaps and hides detail, the way fast scrolling does. Cards never overlap.
    val blur = (speed / 20f).coerceIn(0f, 1f)
    val stretch = 1f + blur * gap / height
    val enter = Motion.Out.transform(phase(t, 0f, 0.5f))
    val first = at.toInt() - 1
    for (i in first..first + 4) {
        if (i < 0) continue
        val y = size.height / 2 - height / 2 + (i - at) * step
        val knock = Motion.In.transform(gone)
        // Once hit, cards fall away to alternating sides.
        val side = if (i % 2 == 0) -1f else 1f
        val left = (size.width - width) / 2 + side * knock * size.width * 0.35f
        rotate(side * knock * 14f, Offset(left + width / 2, y + height / 2)) {
            val tint = lerp(Loud[i.mod(Loud.size)], colors.line, phase(t, LAND - 0.05f, LAND + 0.15f))
            video(i, Offset(left, y + knock * size.height * 0.7f), Size(width, height), tint, stretch, blur, enter * (1 - gone))
        }
    }
}

private fun DrawScope.video(seed: Int, at: Offset, card: Size, tint: Color, stretch: Float, blur: Float, alpha: Float) {
    val height = card.height * stretch
    val top = at.y - (height - card.height) / 2
    drawRoundRect(tint, Offset(at.x, top), Size(card.width, height), CornerRadius(26.dp.toPx() * (1 - blur * 0.8f)), alpha = alpha)
    picture(seed, Rect(Offset(at.x, top), Size(card.width, height)), alpha * (1 - blur * 0.55f))
    val a = alpha * (1 - blur) * 0.95f
    if (a <= 0.01f) return
    val paper = Color.White
    val centre = Offset(at.x + card.width / 2, at.y + card.height * 0.46f)
    val r = card.width * 0.11f
    drawPath(
        Path().apply {
            moveTo(centre.x - r * 0.7f, centre.y - r); lineTo(centre.x + r, centre.y); lineTo(centre.x - r * 0.7f, centre.y + r); close()
        }, paper, alpha = a,
    )
    val side = at.x + card.width - 24.dp.toPx()
    repeat(3) { drawCircle(paper, 7.dp.toPx(), Offset(side, at.y + card.height * 0.58f + it * 26.dp.toPx()), alpha = a) }
    val widths = listOf(0.42f, 0.3f + 0.12f * abs(sin(seed * 1.7f)))
    widths.forEachIndexed { row, share ->
        drawRoundRect(
            paper, Offset(at.x + 18.dp.toPx(), at.y + card.height - 44.dp.toPx() + row * 15.dp.toPx()),
            Size(card.width * share, 7.dp.toPx()), CornerRadius(4.dp.toPx()), alpha = a,
        )
    }
}

/** Four simple pictures, so the feed looks like videos and not like swatches. */
private fun DrawScope.picture(seed: Int, card: Rect, alpha: Float) {
    val shape = Path().apply { addRoundRect(RoundRect(card, CornerRadius(26.dp.toPx()))) }
    val light = Color.White.copy(alpha = 0.26f)
    val dark = Color.Black.copy(alpha = 0.24f)
    val (w, h) = card.size
    clipPath(shape) {
        when (seed.mod(4)) {
            0 -> { // sun over hills
                drawCircle(light, w * 0.24f, card.topLeft + Offset(w * 0.66f, h * 0.27f), alpha)
                drawCircle(dark, w * 0.72f, card.topLeft + Offset(w * 0.16f, h * 1.06f), alpha)
                drawCircle(dark, w * 0.6f, card.topLeft + Offset(w * 0.92f, h * 1.1f), alpha)
            }
            1 -> { // a person
                drawCircle(dark, w * 0.2f, card.topLeft + Offset(w / 2, h * 0.36f), alpha)
                drawCircle(dark, w * 0.46f, card.topLeft + Offset(w / 2, h * 0.93f), alpha)
            }
            2 -> for (ring in 4 downTo 1) // a record
                drawCircle(if (ring % 2 == 0) dark else light, w * 0.13f * ring, card.topLeft + Offset(w / 2, h * 0.42f), alpha)
            else -> for (bar in 0..5) // a road
                drawLine(
                    light, card.topLeft + Offset(w * (0.05f + bar * 0.18f), h * 1.05f),
                    card.topLeft + Offset(w * (0.38f + bar * 0.05f), h * 0.12f), w * 0.045f, alpha = alpha,
                )
        }
    }
}

private fun DrawScope.counter(t: Float, colors: Palette, measurer: TextMeasurer, text: String) {
    val alpha = phase(t, 0.3f, 0.7f) * (1 - phase(t, LAND, LAND + 0.2f))
    if (alpha == 0f) return
    val layout = measurer.measure(text, Type.option)
    val pad = Offset(18.dp.toPx(), 10.dp.toPx())
    val box = Size(layout.size.width + pad.x * 2, layout.size.height + pad.y * 2)
    val at = Offset((size.width - box.width) / 2, size.height - box.height - 12.dp.toPx())
    drawRoundRect(colors.ink, at, box, CornerRadius(box.height / 2), alpha = alpha)
    drawText(layout, colors.paper, at + pad, alpha = alpha)
}

private fun DrawScope.sentence(t: Float, colors: Palette, measurer: TextMeasurer, line: String) {
    val layout = measurer.measure(line, Type.display, constraints = Constraints(maxWidth = (size.width - 56.dp.toPx()).toInt()))
    val origin = Offset(28.dp.toPx(), (size.height - layout.size.height) / 2)
    val last = layout.lineCount - 1
    val close = Motion.In.transform(phase(t, CLOSE, LOOP - 0.15f))
    val shown = Motion.Out.transform(phase(t, LAND + 0.1f, LAND + 0.8f)) * (1 - close)
    if (shown > 0f) drawText(layout, colors.ink, origin + Offset(0f, (1 - shown) * 14.dp.toPx()), alpha = shown)

    if (t < FALL) return
    val radius = 6.5.dp.toPx()
    val home = origin + Offset(layout.getLineRight(last) + radius * 1.7f, layout.getLineBaseline(last) - radius)
    val fall = Motion.In.transform(phase(t, FALL, LAND))
    val since = (t - LAND).coerceAtLeast(0f)
    val bounce = abs(sin(since * 9f)) * 46.dp.toPx() * (1 - phase(since, 0f, 0.8f)).pow(2.4f)
    val big = mix(26.dp.toPx(), radius, Motion.Out.transform(phase(t, LAND - 0.1f, LAND + 0.7f)))
    val y = mix(-40.dp.toPx(), home.y, fall) - bounce
    val x = mix(size.width / 2, home.x, Motion.Out.transform(phase(t, LAND, LAND + 0.8f)))
    drawCircle(colors.spark, big * (1 - close), Offset(x, y))
}
