package io.github.crispinzz.finito.ui.parts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import io.github.crispinzz.finito.ui.theme.Motion

/** Everything that can be tapped gives a little under the finger. */
fun Modifier.press(enabled: Boolean = true, role: Role = Role.Button, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    this.sink(source).clickable(source, indication = null, enabled = enabled, role = role, onClick = onClick)
}

fun Modifier.choose(selected: Boolean, role: Role, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    this.sink(source).selectable(selected, source, indication = null, role = role, onClick = onClick)
}

private fun Modifier.sink(source: MutableInteractionSource): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, Motion.follow(), label = "press")
    graphicsLayer { scaleX = scale; scaleY = scale }
}
