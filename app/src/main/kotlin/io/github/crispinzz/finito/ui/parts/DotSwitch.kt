package io.github.crispinzz.finito.ui.parts

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.mix

/** Off is an open ring at the start of a line. On is the full stop at the end of it. */
@Composable
fun DotSwitch(on: Boolean, modifier: Modifier = Modifier) {
    val at by animateFloatAsState(if (on) 1f else 0f, Motion.land(), label = "switch")
    val colors = Finito.colors
    val tint by animateColorAsState(if (on) colors.dot else colors.soft, label = "tint")
    Canvas(modifier.size(54.dp, 28.dp)) {
        val radius = 11.dp.toPx()
        val y = size.height / 2
        val x = mix(radius + 1.dp.toPx(), size.width - radius - 1.dp.toPx(), at)
        val stroke = 2.dp.toPx()
        drawLine(colors.line, Offset(stroke, y), Offset((x - radius).coerceAtLeast(stroke), y), stroke, StrokeCap.Round)
        drawLine(colors.line, Offset((x + radius).coerceAtMost(size.width - stroke), y), Offset(size.width - stroke, y), stroke, StrokeCap.Round)
        drawCircle(tint, radius - stroke / 2, Offset(x, y), style = Stroke(stroke))
        drawCircle(tint, radius * at.coerceIn(0f, 1f), Offset(x, y))
    }
}
