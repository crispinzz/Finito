package io.github.crispinzz.finito.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.lerp
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.mix
import io.github.crispinzz.finito.ui.theme.phase
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.random.Random

private const val DAYS = 365

/** When each part of the scene happens, in seconds. */
object YearTiming {
    const val COUNTED = 1.5f
    const val GATHER = 2.9f
    const val FLOOD = 4.0f
    const val COVERED = 4.6f
    const val END = 5.6f
}

/**
 * The next year, one dot per day. The lost days turn orange where they fall, gather into a single dot,
 * and that dot floods the screen.
 */
@Composable
fun YearScene(time: () -> Float, lostDays: Int, field: Rect, modifier: Modifier = Modifier) {
    val colors = Finito.colors
    // A fixed seed keeps the same days lost if the scene is drawn again.
    val order = remember { (0 until DAYS).shuffled(Random(7)) }
    val rank = remember { IntArray(DAYS).also { ranks -> order.forEachIndexed { place, day -> ranks[day] = place } } }

    Canvas(modifier) {
        val t = time()
        if (field.isEmpty) return@Canvas
        val columns = ceil(sqrt(DAYS * field.width / field.height)).toInt()
        val rows = ceil(DAYS / columns.toFloat()).toInt()
        val cell = minOf(field.width / columns, field.height / rows)
        val origin = Offset(field.left + (field.width - cell * columns) / 2, field.top + (field.height - cell * rows) / 2)
        val centre = field.center
        val flood = Motion.In.transform(phase(t, YearTiming.FLOOD, YearTiming.COVERED))

        // Kept days first, so the lost ones fly over them.
        if (flood < 1f) for (pass in 0..1) repeat(DAYS) { day ->
            val lost = rank[day] < lostDays
            if (lost != (pass == 1)) return@repeat
            val home = origin + Offset((day % columns + 0.5f) * cell, (day / columns + 0.5f) * cell)
            val appear = Motion.Out.transform(phase(t, day / 365f * 0.9f, day / 365f * 0.9f + 0.4f))
            if (!lost) {
                val fade = 1 - phase(t, YearTiming.GATHER + 0.5f, YearTiming.FLOOD)
                drawCircle(colors.line, cell * 0.2f * appear, home, alpha = fade)
                return@repeat
            }
            val share = rank[day] / lostDays.coerceAtLeast(1).toFloat()
            val turn = Motion.Out.transform(phase(t, YearTiming.COUNTED + share * 0.8f, YearTiming.COUNTED + share * 0.8f + 0.4f))
            val pull = Motion.In.transform(phase(t, YearTiming.GATHER + share * 0.35f, YearTiming.GATHER + share * 0.35f + 0.65f))
            if (pull < 1f) {
                val at = Offset(mix(home.x, centre.x, pull), mix(home.y, centre.y, pull))
                drawCircle(lerp(colors.line, colors.spark, turn), cell * mix(0.2f, 0.36f, turn) * appear, at)
            }
        }

        // The area of the single dot is the sum of the days that went into it.
        val arrived = phase(t, YearTiming.GATHER + 0.6f, YearTiming.FLOOD)
        val gathered = cell * 0.36f * sqrt(lostDays * arrived)
        val reach = hypot(maxOf(centre.x, size.width - centre.x), maxOf(centre.y, size.height - centre.y))
        if (arrived > 0f) drawCircle(colors.spark, mix(gathered, reach, flood), centre)
    }
}
