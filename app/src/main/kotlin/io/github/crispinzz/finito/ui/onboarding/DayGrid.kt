package io.github.crispinzz.finito.ui.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.mix

const val DOT_MINUTES = 15
private const val COLUMNS = 12
private const val DOTS = 24 * 60 / DOT_MINUTES

/** One day as 96 dots. The ones spent on short videos light up and swell in a small wave. */
@Composable
fun DayGrid(minutes: Int, modifier: Modifier = Modifier) {
    val lit by animateFloatAsState(minutes / DOT_MINUTES.toFloat(), Motion.follow(), label = "lit")
    val colors = Finito.colors
    Canvas(modifier) {
        val rows = DOTS / COLUMNS
        val cell = minOf(size.width / COLUMNS, size.height / rows)
        val origin = Offset((size.width - cell * COLUMNS) / 2, (size.height - cell * rows) / 2)
        repeat(DOTS) { i ->
            val on = (lit - i).coerceIn(0f, 1f)
            val edge = (1f - kotlin.math.abs(lit - i - 0.5f) / 2.5f).coerceIn(0f, 1f) * if (lit > 0.5f) 1f else 0f
            val centre = origin + Offset((i % COLUMNS + 0.5f) * cell, (i / COLUMNS + 0.5f) * cell)
            drawCircle(lerp(colors.line, colors.spark, on), cell * (mix(0.15f, 0.31f, on) + edge * 0.07f), centre)
        }
    }
}
