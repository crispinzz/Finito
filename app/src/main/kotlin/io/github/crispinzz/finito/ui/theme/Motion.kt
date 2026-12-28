package io.github.crispinzz.finito.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/** The dot has weight: it falls, lands with one small bounce and stays. Everything else only eases out. */
object Motion {
    val Out = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val In = CubicBezierEasing(0.5f, 0f, 0.9f, 0.4f)

    fun <T> land() = spring<T>(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
    fun <T> follow() = spring<T>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)
    fun <T> settle(millis: Int = 520, delay: Int = 0) = tween<T>(millis, delay, Out)
}

/** Progress of a phase that runs from [start] to [end], clamped to 0..1. */
fun phase(time: Float, start: Float, end: Float): Float = ((time - start) / (end - start)).coerceIn(0f, 1f)

fun mix(from: Float, to: Float, amount: Float): Float = from + (to - from) * amount
