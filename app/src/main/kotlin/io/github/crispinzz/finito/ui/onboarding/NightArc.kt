package io.github.crispinzz.finito.ui.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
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
import io.github.crispinzz.finito.engine.DAY_MINUTES
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val FIRST = 18 * 60
private const val LAST = 26 * 60
private const val STEP = 15
private const val MARKS = 33

/** The evening as an arc of lights, from 18h to 2h. Everything after the dot is switched off. */
@Composable
fun NightArc(minute: Int, onChange: (Int) -> Unit, label: String, spoken: String, modifier: Modifier = Modifier) {
    val unrolled = if (minute < FIRST) minute + DAY_MINUTES else minute
    val share by animateFloatAsState((unrolled - FIRST) / (LAST - FIRST).toFloat(), Motion.follow(), label = "night")
    var held by remember { mutableStateOf(false) }
    val swell by animateFloatAsState(if (held) 1.25f else 1f, Motion.land(), label = "swell")
    val current by rememberUpdatedState(unrolled)
    val change by rememberUpdatedState(onChange)
    val haptic = LocalHapticFeedback.current
    val colors = Finito.colors

    fun choose(amount: Float) {
        val raw = FIRST + amount * (LAST - FIRST)
        val next = ((raw / STEP).roundToInt() * STEP).coerceIn(FIRST, LAST)
        if (next != current) {
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            change(next % DAY_MINUTES)
        }
    }

    Canvas(
        modifier
            .semantics {
                contentDescription = label
                stateDescription = spoken
                progressBarRangeInfo = ProgressBarRangeInfo(unrolled.toFloat(), FIRST.toFloat()..LAST.toFloat(), (LAST - FIRST) / STEP - 1)
                setProgress { choose((it - FIRST) / (LAST - FIRST)); true }
            }
            .pointerInput(Unit) {
                fun follow(at: Offset) {
                    val centre = Offset(size.width / 2f, size.height - 24.dp.toPx())
                    val angle = atan2((centre.y - at.y).coerceAtLeast(0f), at.x - centre.x)
                    choose(1f - (angle / PI.toFloat()))
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    held = true
                    follow(down.position)
                    drag(down.id) { it.consume(); follow(it.position) }
                    held = false
                }
            },
    ) {
        val centre = Offset(size.width / 2, size.height - 24.dp.toPx())
        val radius = minOf(size.width / 2 - 24.dp.toPx(), centre.y - 24.dp.toPx())
        fun on(amount: Float) = (PI * (1 - amount)).toFloat().let { centre + Offset(cos(it) * radius, -sin(it) * radius) }
        repeat(MARKS) { i ->
            val place = i / (MARKS - 1f)
            val awake = ((share - place) * MARKS).coerceIn(0f, 1f)
            drawCircle(lerp(colors.line, colors.ink, awake), (2.5f + awake * 1.5f).dp.toPx(), on(place))
        }
        drawCircle(colors.paper, 24.dp.toPx() * swell, on(share.coerceIn(0f, 1f)))
        drawCircle(colors.dot, 17.dp.toPx() * swell, on(share.coerceIn(0f, 1f)))
    }
}
