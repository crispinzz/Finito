package io.github.crispinzz.finito.ui.parts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.crispinzz.finito.service.Access
import io.github.crispinzz.finito.service.FinitoService
import kotlinx.coroutines.delay

/** [Stopped] is a switch that is on with nothing behind it, which happens after a forced stop. */
enum class AccessState { Off, Stopped, On }

/** Whether the service is really working, checked again every time the person comes back to Finito. */
@Composable
fun rememberAccess(): AccessState {
    val context = LocalContext.current
    var switched by remember { mutableStateOf(Access.isOn(context)) }
    var waited by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        switched = Access.isOn(context)
        onPauseOrDispose { }
    }
    // Android needs a moment to start the service, so an early "stopped" would be a false alarm.
    val running = FinitoService.running
    LaunchedEffect(switched, running) {
        waited = false
        if (switched && !running) { delay(2_500); waited = true }
    }
    return when {
        !switched -> AccessState.Off
        running || !waited -> AccessState.On
        else -> AccessState.Stopped
    }
}
