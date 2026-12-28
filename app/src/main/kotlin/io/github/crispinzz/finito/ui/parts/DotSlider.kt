package io.github.crispinzz.finito.ui.parts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import kotlin.math.roundToInt

/** A line and the dot. The dot swells while held and ticks at every step. */
@Composable
fun DotSlider(
    value: Int,
    onChange: (Int) -> Unit,
    range: IntRange,
    step: Int,
    label: String,
    spoken: String,
    modifier: Modifier = Modifier,
) {
    var held by remember { mutableStateOf(false) }
    val radius by animateFloatAsState(if (held) 20f else 14f, Motion.land(), label = "knob")
    val share by animateFloatAsState((value - range.first).toFloat() / (range.last - range.first), Motion.follow(), label = "share")
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    val haptic = LocalHapticFeedback.current
    val colors = Finito.colors

    fun snap(raw: Float) = ((raw / step).roundToInt() * step).coerceIn(range)

    Canvas(
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .semantics {
                contentDescription = label
                stateDescription = spoken
                progressBarRangeInfo = ProgressBarRangeInfo(
                    value.toFloat(), range.first.toFloat()..range.last.toFloat(), (range.last - range.first) / step - 1,
                )
                setProgress { change(snap(it)); true }
            }
            .pointerInput(range, step) {
                val inset = INSET.dp.toPx()
                fun move(x: Float) {
                    val amount = ((x - inset) / (size.width - inset * 2)).coerceIn(0f, 1f)
                    val next = snap(range.first + amount * (range.last - range.first))
                    if (next != current) {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        change(next)
                    }
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    held = true
                    move(down.position.x)
                    horizontalDrag(down.id) { it.consume(); move(it.position.x) }
                    held = false
                }
            },
    ) {
        val inset = INSET.dp.toPx()
        val y = size.height / 2
        val x = inset + share * (size.width - inset * 2)
        val stroke = 3.dp.toPx()
        drawLine(colors.line, Offset(inset, y), Offset(size.width - inset, y), stroke, StrokeCap.Round)
        drawLine(colors.ink, Offset(inset, y), Offset(x, y), stroke, StrokeCap.Round)
        drawCircle(colors.paper, (radius + 6).dp.toPx(), Offset(x, y))
        drawCircle(colors.dot, radius.dp.toPx(), Offset(x, y))
    }
}

private const val INSET = 20
