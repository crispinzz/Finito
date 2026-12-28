package io.github.crispinzz.finito.ui.parts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.mix
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * A dot that must be held until its ring closes. Letting go early sends it back.
 * Screen readers get a normal click, since they cannot hold.
 */
@Composable
fun HoldDot(
    seconds: Float,
    label: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    dot: Color = Finito.colors.dot,
    track: Color = Finito.colors.line,
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val done by rememberUpdatedState(onDone)

    Canvas(
        modifier
            .size(168.dp)
            .semantics {
                role = Role.Button
                onClick(label) { done(); true }
            }
            .pointerInput(seconds) {
                awaitEachGesture {
                    awaitFirstDown().consume()
                    val rise: Job = scope.launch {
                        var tick = (progress.value * TICKS).toInt()
                        val left = ((1 - progress.value) * seconds * 1000).toInt().coerceAtLeast(1)
                        progress.animateTo(1f, tween(left, easing = LinearEasing)) {
                            val now = (value * TICKS).toInt()
                            if (now > tick) { tick = now; haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick) }
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        done()
                    }
                    waitForUpOrCancellation()
                    if (progress.value < 1f) {
                        rise.cancel()
                        scope.launch { progress.animateTo(0f, Motion.land()) }
                    }
                }
            },
    ) {
        val stroke = 5.dp.toPx()
        val p = progress.value.coerceIn(0f, 1f)
        drawCircle(track, size.minDimension / 2 - stroke / 2, style = Stroke(stroke))
        drawArc(
            dot, -90f, 360f * p, useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2),
            size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        drawCircle(dot, mix(size.minDimension * 0.27f, size.minDimension * 0.43f, p))
    }
}

private const val TICKS = 24
