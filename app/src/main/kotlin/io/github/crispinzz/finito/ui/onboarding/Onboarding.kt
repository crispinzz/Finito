package io.github.crispinzz.finito.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.service.StayOn
import io.github.crispinzz.finito.ui.parts.press
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion

private enum class Step { Opening, Apps, Time, Year, When, Then, Limit, Pace, Night, Pact, Access, StayOn, Ready }

private enum class Flood { None, Spark, Dot }

@Composable
fun Onboarding(store: Store, onDone: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var minutes by rememberSaveable { mutableIntStateOf(120) }
    var trigger by rememberSaveable { mutableStateOf<Trigger?>(null) }
    // A step can fill the screen with the dot, and the header must stay readable on top of it.
    var flood by remember { mutableStateOf(Flood.None) }
    val context = LocalContext.current
    val steps = remember { Step.entries.filter { it != Step.StayOn || StayOn.isMissing(context) } }
    val step = steps[index]

    fun go(to: Int) { flood = Flood.None; index = to.coerceIn(steps.indices) }
    val next = { go(index + 1) }
    val back = { go(index - 1) }
    BackHandler(enabled = index > 0, onBack = back)

    val view = LocalView.current
    val activity = LocalActivity.current
    DisposableEffect(flood) {
        val bars = activity?.let { WindowCompat.getInsetsController(it.window, view) }
        bars?.isAppearanceLightStatusBars = flood != Flood.None
        onDispose { bars?.isAppearanceLightStatusBars = false }
    }

    Box(Modifier.fillMaxSize().background(Finito.colors.paper)) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val way = if (targetState.ordinal > initialState.ordinal) 1 else -1
                (fadeIn(Motion.settle(460, delay = 90)) + slideInHorizontally(Motion.settle(560)) { way * it / 7 }) togetherWith
                    fadeOut(Motion.settle(160))
            },
            label = "step",
        ) { shown ->
            when (shown) {
                Step.Opening -> OpeningStep(next)
                Step.Apps -> AppsStep(store, next)
                Step.Time -> TimeStep(minutes, { minutes = it }, next)
                Step.Year -> YearStep(minutes, { if (step == Step.Year) flood = if (it) Flood.Spark else Flood.None }, next)
                Step.When -> WhenStep(trigger, { trigger = it }) {
                    if (trigger == Trigger.Friends) store.update { it.copy(plan = it.plan.copy(allowShared = true)) }
                    next()
                }
                Step.Then -> ThenStep(store, next)
                Step.Limit -> LimitStep(store, next)
                Step.Pace -> PaceStep(store, minutes, next)
                Step.Night -> NightStep(store, suggested = trigger == Trigger.Bed, next)
                Step.Pact -> PactStep(store, minutes, { if (step == Step.Pact) flood = if (it) Flood.Dot else Flood.None }, next)
                Step.Access -> AccessStep(next)
                Step.StayOn -> StayOnStep(next)
                Step.Ready -> ReadyStep(store, onDone)
            }
        }
        if (step != Step.Opening) Header(
            progress = index / (steps.size - 1f),
            ink = when (flood) { Flood.None -> Finito.colors.ink; Flood.Spark -> Finito.colors.onSpark; Flood.Dot -> Finito.colors.onDot },
            line = when (flood) { Flood.None -> Finito.colors.line; else -> Finito.colors.onDot.copy(alpha = 0.22f) },
            onBack = back,
        )
    }
}

/** The dot walks along the line as the questions go by. */
@Composable
private fun Header(progress: Float, ink: Color, line: Color, onBack: () -> Unit) {
    val at by animateFloatAsState(progress, Motion.land(), label = "progress")
    val label = stringResource(R.string.back)
    Row(Modifier.fillMaxWidth().statusBarsPadding().height(HEADER.dp).padding(start = 12.dp, end = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(48.dp).press(onClick = onBack).semantics { contentDescription = label }) {
            val c = center
            val arm = 7.dp.toPx()
            val stroke = 2.2.dp.toPx()
            drawLine(ink, c + Offset(-arm, 0f), c + Offset(arm, 0f), stroke, StrokeCap.Round)
            drawLine(ink, c + Offset(-arm, 0f), c + Offset(-arm * 0.15f, -arm * 0.85f), stroke, StrokeCap.Round)
            drawLine(ink, c + Offset(-arm, 0f), c + Offset(-arm * 0.15f, arm * 0.85f), stroke, StrokeCap.Round)
        }
        Canvas(Modifier.weight(1f).height(24.dp).padding(start = 12.dp)) {
            val y = size.height / 2
            val stroke = 2.dp.toPx()
            val x = size.width * at
            drawLine(line, Offset(0f, y), Offset(size.width, y), stroke, StrokeCap.Round)
            drawLine(ink, Offset(0f, y), Offset(x, y), stroke, StrokeCap.Round)
            drawCircle(ink, 5.5.dp.toPx(), Offset(x, y))
        }
    }
}

const val HEADER = 56
