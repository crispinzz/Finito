package io.github.crispinzz.finito.ui.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import io.github.crispinzz.finito.engine.Plan
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion

private const val DAYS = 15
private const val STACK = 9

/** The next two weeks, one column a day. Each stack is that day's limit compared with today's habit. */
@Composable
fun PaceChart(plan: Plan, modifier: Modifier = Modifier) {
    val colors = Finito.colors
    val top = maxOf(plan.habitMinutes, plan.goalMinutes, 1)
    val heights: List<State<Float>> = List(DAYS) { day ->
        animateFloatAsState(
            plan.limitOn(plan.startDay + day) / top.toFloat() * STACK,
            Motion.settle(420, delay = day * 18), label = "day$day",
        )
    }
    Canvas(modifier) {
        val cell = minOf(size.width / DAYS, size.height / STACK)
        val left = (size.width - cell * DAYS) / 2
        heights.forEachIndexed { day, height ->
            repeat(STACK) { level ->
                val on = (height.value - level).coerceIn(0f, 1f)
                val at = Offset(left + (day + 0.5f) * cell, size.height - (level + 0.5f) * cell)
                drawCircle(lerp(colors.line, colors.spark, on), cell * (0.12f + 0.2f * on), at)
            }
        }
    }
}
