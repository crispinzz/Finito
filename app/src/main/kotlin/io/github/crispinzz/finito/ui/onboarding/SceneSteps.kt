package io.github.crispinzz.finito.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.engine.Cost
import io.github.crispinzz.finito.engine.Pace
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.service.Access
import io.github.crispinzz.finito.service.StayOn
import io.github.crispinzz.finito.ui.parts.Choice
import io.github.crispinzz.finito.ui.parts.HoldDot
import io.github.crispinzz.finito.ui.parts.MainButton
import io.github.crispinzz.finito.ui.parts.Page
import io.github.crispinzz.finito.ui.parts.QuietButton
import io.github.crispinzz.finito.ui.parts.clock
import io.github.crispinzz.finito.ui.parts.duration
import io.github.crispinzz.finito.ui.parts.installed
import io.github.crispinzz.finito.ui.parts.press
import io.github.crispinzz.finito.ui.parts.AccessState
import io.github.crispinzz.finito.ui.parts.rememberAccess
import io.github.crispinzz.finito.ui.parts.resources
import io.github.crispinzz.finito.ui.parts.sentenceList
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words
import io.github.crispinzz.finito.ui.theme.phase
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun YearStep(minutes: Int, onFlood: (Boolean) -> Unit, onNext: () -> Unit) {
    val days = Cost.daysPerYear(minutes)
    val calm = Finito.calm
    var seen by rememberSaveable { mutableStateOf(false) }
    var time by remember { mutableFloatStateOf(if (seen || calm) YearTiming.END else 0f) }
    var field by remember { mutableStateOf(Rect.Zero) }
    val covered by remember { derivedStateOf { time >= YearTiming.FLOOD + 0.35f } }
    val counted by remember(days) {
        derivedStateOf { (days * phase(time, YearTiming.COUNTED, YearTiming.COUNTED + 1.1f)).roundToInt() }
    }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (time < YearTiming.END) withFrameNanos { time = (it - start) / 1e9f }
        seen = true
    }
    LaunchedEffect(covered) { onFlood(covered) }
    val colors = Finito.colors

    Box(Modifier.fillMaxSize()) {
        YearScene({ time }, days, field, Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(top = HEADER.dp, start = 28.dp, end = 28.dp, bottom = 20.dp)
                .graphicsLayer { alpha = 1 - phase(time, YearTiming.GATHER, YearTiming.GATHER + 0.4f) },
        ) {
            Title(stringResource(R.string.year_title), stringResource(R.string.year_grid))
            Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 28.dp).onGloballyPositioned { field = it.boundsInRoot() })
        }
        if (covered) Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(top = HEADER.dp, start = 28.dp, end = 28.dp, bottom = 20.dp)
                .graphicsLayer {
                    val shown = Motion.Out.transform(phase(time, YearTiming.COVERED - 0.1f, YearTiming.END))
                    alpha = shown
                    translationY = (1 - shown) * 24.dp.toPx()
                },
        ) {
            Spacer(Modifier.weight(1f))
            Words("$counted", Type.number.copy(fontSize = Type.number.fontSize * 1.9f, lineHeight = Type.number.lineHeight * 1.7f), color = colors.onSpark)
            Words(stringResource(R.string.year_unit), Type.display, color = colors.onSpark)
            Words(stringResource(R.string.year_result, resources().duration(minutes)), Type.body, Modifier.padding(top = 18.dp), color = colors.onSparkSoft)
            Spacer(Modifier.weight(1f))
            MainButton(stringResource(R.string.year_next), onNext, fill = colors.onSpark, content = colors.spark)
        }
    }
}

@Composable
fun PaceStep(store: Store, totalMinutes: Int, onNext: () -> Unit) {
    val plan = store.choices.plan
    LaunchedEffect(Unit) {
        val perApp = totalMinutes / store.choices.apps.size.coerceAtLeast(1)
        store.update { it.copy(plan = it.plan.copy(habitMinutes = perApp, startDay = Store.today())) }
    }
    val today = plan.limitOn(plan.startDay)
    Page(HEADER, action = { MainButton(stringResource(R.string.next), onNext) }) {
        Title(
            stringResource(R.string.pace_title),
            stringResource(R.string.pace_first, if (today == 0) stringResource(R.string.limit_none).lowercase() else resources().duration(today)),
        )
        PaceChart(plan, Modifier.fillMaxWidth().padding(top = 28.dp).aspectRatio(15f / 9f))
        Spacer(Modifier.height(20.dp))
        listOf(Pace.Now to R.string.pace_now, Pace.Week to R.string.pace_week, Pace.TwoWeeks to R.string.pace_two).forEach { (pace, text) ->
            Choice(stringResource(text), plan.pace == pace, { store.update { it.copy(plan = it.plan.copy(pace = pace)) } })
        }
    }
}

const val USUAL_NIGHT = 22 * 60

@Composable
fun NightStep(store: Store, suggested: Boolean, onNext: () -> Unit) {
    var minute by rememberSaveable { mutableStateOf(store.choices.plan.nightStart ?: if (suggested) USUAL_NIGHT else USUAL_NIGHT + 60) }
    fun save(start: Int?) { store.update { it.copy(plan = it.plan.copy(nightStart = start)) }; onNext() }
    Page(HEADER, action = {
        MainButton(stringResource(R.string.next), { save(minute) })
        QuietButton(stringResource(R.string.night_none), { save(null) })
    }) {
        Title(stringResource(R.string.night_title), stringResource(R.string.night_hint))
        NightEditor(minute) { minute = it }
    }
}

@Composable
fun NightEditor(minute: Int, onChange: (Int) -> Unit) {
    val spoken = resources().clock(minute)
    Box(Modifier.fillMaxWidth().padding(top = 40.dp), Alignment.BottomCenter) {
        NightArc(minute, onChange, stringResource(R.string.night_label), spoken, Modifier.fillMaxWidth().aspectRatio(1.72f))
        Words(spoken, Type.number.copy(fontSize = Type.number.fontSize * 0.78f), Modifier.padding(bottom = 20.dp), align = TextAlign.Center)
    }
}

@Composable
fun PactStep(store: Store, totalMinutes: Int, onFlood: (Boolean) -> Unit, onNext: () -> Unit) {
    val choices = store.choices
    val plan = choices.plan
    val res = resources()
    val colors = Finito.colors
    var sealed by remember { mutableStateOf(false) }
    val flood = remember { Animatable(0f) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(sealed) {
        if (!sealed) return@LaunchedEffect
        onFlood(true)
        flood.animateTo(1f, Motion.settle(900))
        kotlinx.coroutines.delay(750)
        onNext()
    }
    val names = res.sentenceList(choices.apps.map(Platform::label))
    val lines = buildList {
        add(if (plan.goalMinutes == 0) stringResource(R.string.pact_apps_none, names) else stringResource(R.string.pact_apps, names, res.duration(plan.goalMinutes)))
        if (plan.pace != Pace.Now) add(stringResource(R.string.pact_ease, plan.pace.days))
        plan.nightStart?.let { add(stringResource(R.string.pact_night, res.clock(it))) }
        if (choices.intention != null) add(stringResource(R.string.pact_then, stringResource(choices.intention.text)))
    }
    Box(Modifier.fillMaxSize()) {
        Page(HEADER, action = {
            HoldDot(1.8f, stringResource(R.string.pact_hold), { sealed = true }, Modifier.onGloballyPositioned { origin = it.boundsInRoot().center })
            Words(stringResource(R.string.pact_hold), Type.small, Modifier.padding(top = 14.dp), color = colors.soft, align = TextAlign.Center)
        }) {
            Title(stringResource(R.string.pact_title))
            lines.forEach { Words(it, Type.option, Modifier.padding(top = 20.dp)) }
            val back = Cost.daysBackPerYear(totalMinutes, plan.goalMinutes, choices.apps.size)
            if (back > 0) Words(stringResource(R.string.pact_back, back), Type.body, Modifier.padding(top = 28.dp), color = colors.soft)
        }
        if (sealed) Canvas(Modifier.fillMaxSize()) {
            drawCircle(colors.dot, 70.dp.toPx() + hypot(size.width, size.height) * flood.value, origin)
        }
        if (sealed) Box(Modifier.fillMaxSize().graphicsLayer { alpha = phase(flood.value, 0.5f, 1f) }, Alignment.Center) {
            Words(stringResource(R.string.pact_done), Type.number.copy(fontSize = Type.display.fontSize * 1.25f), color = colors.onDot, align = TextAlign.Center)
        }
    }
}

/** The way out of a locked switch. Each stage is the next thing to do. */
private enum class Unlock { Try, Allow, TurnOn }

@Composable
fun AccessStep(onNext: () -> Unit) {
    val context = LocalContext.current
    val on = rememberAccess() == AccessState.On
    val mayBeRestricted = remember { Access.mayBeRestricted(context) }
    var unlock by rememberSaveable { mutableStateOf<Unlock?>(null) }
    // What to show if the person comes back and the switch is still off.
    var after by rememberSaveable { mutableStateOf<Unlock?>(null) }
    LaunchedEffect(on) { if (on) onNext() }
    LifecycleResumeEffect(Unit) {
        if (after != null && mayBeRestricted && !Access.isOn(context)) unlock = after
        after = null
        onPauseOrDispose { }
    }
    val openAccess = { after = Unlock.Allow; Access.openSettings(context) }
    val openInfo = { after = Unlock.TurnOn; Access.openAppInfo(context) }

    val stage = unlock
    if (stage == null) Page(HEADER, action = {
        MainButton(stringResource(R.string.access_open), openAccess)
        QuietButton(stringResource(R.string.access_later), onNext)
    }) {
        Title(stringResource(R.string.access_title), stringResource(R.string.access_body))
        WhatItSees()
        Words(stringResource(R.string.access_how), Type.body, Modifier.padding(top = 28.dp))
        if (mayBeRestricted) Words(
            stringResource(R.string.access_blocked), Type.body,
            Modifier.padding(top = 8.dp).press { unlock = Unlock.Try }.heightIn(min = 48.dp).padding(vertical = 10.dp),
            color = Finito.colors.soft,
        )
    } else Page(HEADER, action = {
        if (stage == Unlock.Allow) {
            MainButton(stringResource(R.string.unlock_open), openInfo)
            QuietButton(stringResource(R.string.access_open), openAccess)
        } else MainButton(stringResource(R.string.access_open), openAccess)
        QuietButton(stringResource(R.string.access_later), onNext)
    }) {
        Title(stringResource(R.string.unlock_title), stringResource(R.string.unlock_body))
        listOf(R.string.unlock_try, R.string.unlock_allow, R.string.unlock_on).forEachIndexed { i, text ->
            val color = if (i == stage.ordinal) Finito.colors.ink else Finito.colors.soft
            Row(Modifier.padding(top = if (i == 0) 32.dp else 22.dp)) {
                Words("${i + 1}", Type.option, Modifier.width(32.dp), color = color)
                Words(stringResource(text), Type.option, color = color)
            }
        }
    }
}

/** Asks for the one Xiaomi setting that keeps the service alive. */
@Composable
fun StayOnStep(onNext: () -> Unit) {
    val context = LocalContext.current
    var asked by rememberSaveable { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        if (asked && StayOn.isAllowed(context) == true) onNext()
        onPauseOrDispose { }
    }
    Page(HEADER, action = {
        MainButton(stringResource(R.string.stay_open), { asked = true; StayOn.openSettings(context) })
        QuietButton(stringResource(if (asked) R.string.stay_done else R.string.access_later), onNext)
    }) {
        Title(stringResource(R.string.stay_title), stringResource(R.string.stay_body))
        Words(stringResource(R.string.stay_how), Type.option, Modifier.padding(top = 32.dp))
    }
}

@Composable
fun WhatItSees() {
    listOf(R.string.access_sees to R.string.access_sees_text, R.string.access_not to R.string.access_not_text).forEach { (title, text) ->
        Words(stringResource(title), Type.option, Modifier.padding(top = 28.dp))
        Words(stringResource(text), Type.body, Modifier.padding(top = 6.dp), color = Finito.colors.soft)
    }
}

@Composable
fun ReadyStep(store: Store, onDone: () -> Unit) {
    val context = LocalContext.current
    val on = rememberAccess() == AccessState.On
    val target = remember { store.choices.apps.firstOrNull { context.packageManager.installed(it) != null } }
    fun finish() { store.update { it.copy(onboarded = true) }; onDone() }
    Page(HEADER, action = {
        if (on && target != null) {
            MainButton(stringResource(R.string.ready_test, target.label), {
                finish()
                Access.openApp(context, context.packageManager.installed(target).orEmpty())
            })
            QuietButton(stringResource(R.string.ready_home), ::finish)
        } else MainButton(stringResource(R.string.ready_home), ::finish)
    }) {
        Words(stringResource(if (on) R.string.ready_title else R.string.ready_off_title), Type.number, Modifier.padding(top = 96.dp))
        Words(
            when {
                !on -> stringResource(R.string.ready_off_body)
                target != null -> stringResource(R.string.ready_body, target.label)
                else -> stringResource(R.string.apps_hint)
            },
            Type.option, Modifier.padding(top = 20.dp), color = Finito.colors.soft,
        )
    }
}
