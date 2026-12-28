package io.github.crispinzz.finito.ui.parts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.crispinzz.finito.service.Access

/** Whether the service is on, checked again every time the person comes back to Finito. */
@Composable
fun rememberAccess(): Boolean {
    val context = LocalContext.current
    var on by remember { mutableStateOf(Access.isOn(context)) }
    LifecycleResumeEffect(Unit) {
        on = Access.isOn(context)
        onPauseOrDispose { }
    }
    return on
}
