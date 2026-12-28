package io.github.crispinzz.finito.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.data.Intention
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.ui.parts.AppIcon
import io.github.crispinzz.finito.ui.parts.Choice
import io.github.crispinzz.finito.ui.parts.DotSlider
import io.github.crispinzz.finito.ui.parts.DotSwitch
import io.github.crispinzz.finito.ui.parts.LanguagePicker
import io.github.crispinzz.finito.ui.parts.MainButton
import io.github.crispinzz.finito.ui.parts.Page
import io.github.crispinzz.finito.ui.parts.choose
import io.github.crispinzz.finito.ui.parts.duration
import io.github.crispinzz.finito.ui.parts.installed
import io.github.crispinzz.finito.ui.parts.resources
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words

enum class Trigger(val text: Int, val reply: Int) {
    Bed(R.string.when_bed, R.string.when_bed_reply),
    Bored(R.string.when_bored, R.string.when_bored_reply),
    Avoiding(R.string.when_avoid, R.string.when_avoid_reply),
    Friends(R.string.when_friends, R.string.when_friends_reply),
}

@Composable
fun Title(text: String, hint: String? = null) {
    Words(text, Type.title, Modifier.padding(top = 20.dp))
    if (hint != null) Words(hint, Type.body, Modifier.padding(top = 10.dp), color = Finito.colors.soft)
}

@Composable
fun OpeningStep(onNext: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        LanguagePicker(Modifier.padding(top = 8.dp))
        OpeningScene(Modifier.weight(1f).fillMaxWidth())
        Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            MainButton(stringResource(R.string.open_start), onNext)
            Words(stringResource(R.string.open_note), Type.small, Modifier.padding(top = 16.dp), color = Finito.colors.soft, align = TextAlign.Center)
        }
    }
}

@Composable
fun AppsStep(store: Store, onNext: () -> Unit) {
    val packages = LocalContext.current.packageManager
    // Apps that are on the phone come first; the others stay reachable below.
    val order = remember { Platform.entries.sortedBy { if (packages.installed(it) != null) 0 else 1 } }
    val chosen = store.choices.apps
    Page(HEADER, action = {
        MainButton(stringResource(if (chosen.isEmpty()) R.string.apps_next_none else R.string.next), onNext, enabled = chosen.isNotEmpty())
    }) {
        Title(stringResource(R.string.apps_title), stringResource(R.string.apps_hint))
        Spacer(Modifier.height(18.dp))
        order.forEach { platform ->
            AppRow(platform, platform in chosen, note = when {
                packages.installed(platform) == null -> stringResource(R.string.apps_missing)
                !platform.verified -> stringResource(R.string.apps_testing)
                else -> platform.videos
            }) { on -> store.update { it.copy(apps = if (on) it.apps + platform else it.apps - platform) } }
        }
    }
}

@Composable
fun AppRow(platform: Platform, on: Boolean, note: String, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(on, interactionSource = null, indication = null, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 72.dp).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(platform)
        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Words(platform.label, Type.option)
            Words(note, Type.small, color = Finito.colors.soft)
        }
        DotSwitch(on)
    }
}

@Composable
fun TimeStep(minutes: Int, onChange: (Int) -> Unit, onNext: () -> Unit) {
    val spoken = resources().duration(minutes)
    Page(HEADER, action = { MainButton(stringResource(R.string.next), onNext) }) {
        Title(stringResource(R.string.time_title))
        Words(spoken, Type.number, Modifier.padding(top = 28.dp))
        DotSlider(minutes, onChange, 15..600, DOT_MINUTES, stringResource(R.string.time_label), spoken, Modifier.padding(top = 12.dp))
        DayGrid(minutes, Modifier.fillMaxWidth().padding(top = 12.dp).aspectRatio(12f / 8f))
        Words(stringResource(R.string.time_grid), Type.small, Modifier.padding(top = 12.dp), color = Finito.colors.soft)
    }
}

@Composable
fun WhenStep(trigger: Trigger?, onChange: (Trigger) -> Unit, onNext: () -> Unit) {
    Page(HEADER, action = { MainButton(stringResource(R.string.next), onNext, enabled = trigger != null) }) {
        Title(stringResource(R.string.when_title))
        Spacer(Modifier.height(20.dp))
        Trigger.entries.forEach { Choice(stringResource(it.text), it == trigger, { onChange(it) }) }
        AnimatedContent(trigger, transitionSpec = { fadeIn(Motion.settle()) togetherWith fadeOut(Motion.settle(120)) }, label = "reply") { shown ->
            if (shown != null) Words(
                stringResource(shown.reply), Type.body,
                Modifier.fillMaxWidth().padding(top = 28.dp).semantics { liveRegion = LiveRegionMode.Polite }, color = Finito.colors.soft,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThenStep(store: Store, onNext: () -> Unit) {
    val chosen = store.choices.intention
    Page(HEADER, action = { MainButton(stringResource(R.string.next), onNext, enabled = chosen != null) }) {
        val colors = Finito.colors
        val start = stringResource(R.string.then_title)
        val end = chosen?.let { stringResource(it.text) }
        Words(
            buildAnnotatedString {
                append(start); append(' ')
                if (end == null) withStyle(SpanStyle(colors.line)) { append("______") } else append(end)
                append('.')
            },
            Type.display, Modifier.padding(top = 20.dp).animateContentSize(Motion.settle()),
        )
        Words(stringResource(R.string.then_hint), Type.body, Modifier.padding(top = 16.dp), color = colors.soft)
        FlowRow(
            Modifier.padding(top = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Intention.entries.forEach { option ->
                val on = option == chosen
                Words(
                    stringResource(option.text), Type.option,
                    Modifier.choose(on, Role.RadioButton) { store.update { it.copy(intention = option) } }
                        .border(2.dp, if (on) colors.dot else colors.line, CircleShape)
                        .padding(horizontal = 22.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
fun LimitStep(store: Store, onNext: () -> Unit) {
    Page(HEADER, action = { MainButton(stringResource(R.string.next), onNext) }) {
        Title(stringResource(R.string.limit_title))
        LimitEditor(store.choices.plan.goalMinutes) { goal -> store.update { it.copy(plan = it.plan.copy(goalMinutes = goal)) } }
        SharedRow(store.choices.plan.allowShared) { on -> store.update { it.copy(plan = it.plan.copy(allowShared = on)) } }
    }
}

@Composable
fun LimitEditor(goal: Int, onChange: (Int) -> Unit) {
    val spoken = if (goal == 0) stringResource(R.string.limit_none) else resources().duration(goal)
    Words(spoken, Type.number, Modifier.padding(top = 28.dp))
    DotSlider(goal, onChange, 0..30, 5, stringResource(R.string.limit_label), spoken, Modifier.padding(top = 12.dp))
    Words(
        stringResource(if (goal == 0) R.string.limit_none_hint else R.string.limit_some_hint),
        Type.body, Modifier.padding(top = 8.dp), color = Finito.colors.soft,
    )
}

@Composable
fun SharedRow(on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 32.dp)
            .toggleable(on, interactionSource = null, indication = null, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Words(stringResource(R.string.shared_title), Type.option)
            Words(stringResource(R.string.shared_hint), Type.small, Modifier.padding(top = 2.dp), color = Finito.colors.soft)
        }
        DotSwitch(on)
    }
}
