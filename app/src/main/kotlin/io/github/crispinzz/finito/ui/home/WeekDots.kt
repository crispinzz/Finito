package io.github.crispinzz.finito.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.ui.parts.duration
import io.github.crispinzz.finito.ui.parts.resources
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words
import java.time.LocalDate
import java.time.format.TextStyle
import kotlin.math.ceil

private const val STACK = 8
private val CELL = 16.dp

/** Minutes per dot, chosen so the busiest day fits in the stack. */
fun minutesPerDot(minutes: List<Int>): Int {
    val top = minutes.maxOrNull() ?: 0
    return listOf(5, 10, 15, 30, 60).firstOrNull { top <= it * STACK } ?: 180
}

/** The last seven days. An empty day keeps one hollow place, so nothing watched still looks like a day. */
@Composable
fun WeekDots(today: LocalDate, minutes: List<Int>, modifier: Modifier = Modifier) {
    val unit = minutesPerDot(minutes)
    // Only as tall as the busiest day, so a quiet week takes little room.
    val tallest = maxOf(2, minutes.maxOf { ceil(it / unit.toFloat()).toInt() })
    val colors = Finito.colors
    val locale = LocalConfiguration.current.locales[0]
    val res = resources()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        minutes.forEachIndexed { i, amount ->
            val date = today.minusDays((minutes.lastIndex - i).toLong())
            val spoken = "${date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)}: ${res.duration(amount)}"
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = spoken }, horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.fillMaxWidth().height(CELL * tallest)) {
                    val cell = CELL.toPx()
                    val dots = ceil(amount / unit.toFloat()).toInt()
                    repeat(maxOf(dots, 1)) { level ->
                        val at = Offset(size.width / 2, size.height - (level + 0.5f) * cell)
                        drawCircle(if (level < dots) colors.spark else colors.line, cell * if (level < dots) 0.36f else 0.18f, at)
                    }
                }
                Words(
                    date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale), Type.small, Modifier.padding(top = 8.dp),
                    color = if (i == minutes.lastIndex) colors.ink else colors.soft,
                )
            }
        }
    }
}
