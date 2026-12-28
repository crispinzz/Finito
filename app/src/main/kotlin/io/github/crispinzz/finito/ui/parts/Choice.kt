package io.github.crispinzz.finito.ui.parts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words

/** One answer out of several. No box around it: the filled dot is enough. */
@Composable
fun Choice(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().choose(selected, Role.RadioButton, onClick).heightIn(min = 64.dp).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Mark(selected)
        Words(text, Type.option, Modifier.padding(start = 18.dp))
    }
}

@Composable
fun Mark(on: Boolean, modifier: Modifier = Modifier) {
    val fill by animateFloatAsState(if (on) 1f else 0f, Motion.land(), label = "mark")
    val colors = Finito.colors
    Canvas(modifier.size(24.dp)) {
        val stroke = 2.dp.toPx()
        drawCircle(if (on) colors.dot else colors.soft, size.minDimension / 2 - stroke / 2, style = Stroke(stroke))
        drawCircle(colors.dot, size.minDimension / 2 * fill.coerceAtLeast(0f))
    }
}
