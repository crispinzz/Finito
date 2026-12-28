package io.github.crispinzz.finito.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.annotation.StringRes
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.service.Access
import io.github.crispinzz.finito.service.StayOn
import io.github.crispinzz.finito.ui.onboarding.AppRow
import io.github.crispinzz.finito.ui.parts.duration
import io.github.crispinzz.finito.ui.parts.installed
import io.github.crispinzz.finito.ui.parts.press
import io.github.crispinzz.finito.ui.parts.AccessState
import io.github.crispinzz.finito.ui.parts.rememberAccess
import io.github.crispinzz.finito.ui.parts.resources
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words
import java.time.LocalDate

@Composable
fun Home(store: Store, onSettings: () -> Unit, onLoosen: (() -> Unit) -> Unit) {
    val context = LocalContext.current
    val access = rememberAccess()
    val res = resources()
    val colors = Finito.colors
    val today = LocalDate.now()
    val day = today.toEpochDay()
    val packages = context.packageManager
    val apps = remember { Platform.entries.filter { packages.installed(it) != null } }

    Box(Modifier.fillMaxSize().background(colors.paper), Alignment.TopCenter) {
        Column(
            Modifier.statusBarsPadding().widthIn(max = 560.dp).fillMaxSize().verticalScroll(rememberScrollState())
                .navigationBarsPadding().padding(horizontal = 28.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Words(
                    stringResource(R.string.app_name) + ".",
                    Type.option, Modifier.weight(1f),
                )
                SettingsButton(onSettings)
            }

            var mayFall by remember { mutableStateOf(false) }
            LifecycleResumeEffect(Unit) {
                mayFall = StayOn.isMissing(context) && StayOn.isAllowed(context) == false
                onPauseOrDispose { }
            }
            when {
                access == AccessState.Off -> Notice(R.string.home_off, R.string.home_off_hint, R.string.home_turn_on) { Access.openSettings(context) }
                access == AccessState.Stopped -> Notice(R.string.home_stopped, R.string.home_stopped_hint, R.string.home_fix) { Access.openSettings(context) }
                mayFall -> Notice(R.string.home_fragile, R.string.home_fragile_hint, R.string.home_fix) { StayOn.openSettings(context) }
            }

            val minutes = store.secondsUsed(day) / 60
            Words(res.duration(minutes), Type.number, Modifier.padding(top = 44.dp))
            Words(stringResource(R.string.home_today), Type.option, Modifier.padding(top = 6.dp))
            val endings = store.endings(day)
            Words(
                if (endings == 0) stringResource(R.string.home_endings_none) else res.getQuantityString(R.plurals.home_endings, endings, endings),
                Type.body, Modifier.padding(top = 6.dp), color = colors.soft,
            )

            val week = (6 downTo 0).map { store.secondsUsed(day - it) / 60 }
            Words(stringResource(R.string.home_week), Type.option, Modifier.padding(top = 52.dp))
            Words(
                if (week.all { it == 0 }) stringResource(R.string.home_week_empty) else stringResource(R.string.home_week_unit, minutesPerDot(week)),
                Type.small, Modifier.padding(top = 2.dp), color = colors.soft,
            )
            WeekDots(today, week, Modifier.padding(top = 16.dp))

            Words(stringResource(R.string.home_apps), Type.option, Modifier.padding(top = 48.dp, bottom = 6.dp))
            apps.forEach { platform ->
                val active = platform in store.choices.apps
                AppRow(platform, active, note(store, platform, day)) { turnOn ->
                    if (turnOn) store.update { it.copy(apps = it.apps + platform) }
                    else onLoosen { store.update { it.copy(apps = it.apps - platform) } }
                }
            }
            Box(Modifier.size(32.dp))
        }
    }
}

@Composable
private fun note(store: Store, platform: Platform, day: Long): String {
    if (platform !in store.choices.apps) return stringResource(R.string.home_app_free)
    val limit = store.choices.plan.limitOn(day)
    val left = limit - store.secondsUsed(platform, day) / 60
    return when {
        limit == 0 -> stringResource(R.string.home_app_none)
        left <= 0 -> stringResource(R.string.home_app_ended)
        else -> stringResource(R.string.home_app_left, resources().duration(left))
    }
}

@Composable
private fun Notice(@StringRes title: Int, @StringRes hint: Int, @StringRes action: Int, onClick: () -> Unit) {
    val colors = Finito.colors
    Row(
        Modifier.fillMaxWidth().padding(top = 20.dp).press(onClick = onClick).clip(RoundedCornerShape(26.dp)).background(colors.dot)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Words(stringResource(title), Type.option, color = colors.onDot)
            Words(stringResource(hint), Type.small, Modifier.padding(top = 2.dp), color = colors.onDotSoft)
        }
        Words(stringResource(action), Type.action, color = colors.onDot)
    }
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    val colors = Finito.colors
    val label = stringResource(R.string.settings)
    // Two sliders made of the same line and dot as every other control.
    Canvas(Modifier.size(48.dp).press(onClick = onClick).semantics { contentDescription = label }) {
        val half = 10.dp.toPx()
        val stroke = 2.2.dp.toPx()
        listOf(-5.dp.toPx() to -4.dp.toPx(), 5.dp.toPx() to 4.dp.toPx()).forEach { (dy, dx) ->
            val c = center + Offset(0f, dy)
            drawLine(colors.ink, c - Offset(half, 0f), c + Offset(half, 0f), stroke)
            drawCircle(colors.paper, 4.5.dp.toPx(), c + Offset(dx, 0f))
            drawCircle(colors.ink, 3.4.dp.toPx(), c + Offset(dx, 0f), style = Stroke(stroke))
        }
    }
}
