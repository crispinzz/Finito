package io.github.crispinzz.finito.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import io.github.crispinzz.finito.service.StayOn
import io.github.crispinzz.finito.ui.onboarding.StayOnStep
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.engine.Loosening
import io.github.crispinzz.finito.engine.Plan
import io.github.crispinzz.finito.ui.onboarding.LimitEditor
import io.github.crispinzz.finito.ui.onboarding.NightEditor
import io.github.crispinzz.finito.ui.onboarding.SharedRow
import io.github.crispinzz.finito.ui.onboarding.ThenStep
import io.github.crispinzz.finito.ui.onboarding.Title
import io.github.crispinzz.finito.ui.onboarding.USUAL_NIGHT
import io.github.crispinzz.finito.ui.onboarding.WhatItSees
import io.github.crispinzz.finito.ui.parts.LanguagePicker
import io.github.crispinzz.finito.ui.parts.MainButton
import io.github.crispinzz.finito.ui.parts.Page
import io.github.crispinzz.finito.ui.parts.QuietButton
import io.github.crispinzz.finito.ui.parts.clock
import io.github.crispinzz.finito.ui.parts.duration
import io.github.crispinzz.finito.ui.parts.press
import io.github.crispinzz.finito.ui.parts.resources
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words

private enum class Panel { List, Limit, Night, Then, Privacy, Erase, StayOn }

@Composable
fun SettingsScreen(store: Store, onLoosen: (() -> Unit) -> Unit, onRestart: () -> Unit, onErase: () -> Unit, onClose: () -> Unit) {
    var panel by rememberSaveable { mutableStateOf(Panel.List) }
    val toList = { panel = Panel.List }
    BackHandler { if (panel == Panel.List) onClose() else toList() }

    fun save(change: (Plan) -> Plan) {
        val before = store.choices.plan
        val after = change(before)
        val apply = { store.update { it.copy(plan = after) } }
        if (Loosening.isLooser(before, after)) onLoosen(apply) else apply()
    }

    Box(Modifier.fillMaxSize().background(Finito.colors.paper)) {
        AnimatedContent(panel, transitionSpec = { fadeIn(Motion.settle(360)) togetherWith fadeOut(Motion.settle(120)) }, label = "panel") { shown ->
            when (shown) {
                Panel.List -> SettingsList(store, { panel = it }, { on -> save { it.copy(allowShared = on) } }, onRestart, onClose)
                Panel.Limit -> {
                    var goal by rememberSaveable { mutableIntStateOf(store.choices.plan.goalMinutes) }
                    Page(TOP, action = {
                        MainButton(stringResource(R.string.save), { save { it.withLimit(goal) }; toList() })
                        QuietButton(stringResource(R.string.cancel), toList)
                    }) {
                        Title(stringResource(R.string.settings_limit))
                        LimitEditor(goal) { goal = it }
                    }
                }
                Panel.Night -> {
                    var minute by rememberSaveable { mutableIntStateOf(store.choices.plan.nightStart ?: USUAL_NIGHT) }
                    Page(TOP, action = {
                        MainButton(stringResource(R.string.save), { save { it.copy(nightStart = minute) }; toList() })
                        QuietButton(stringResource(R.string.night_none), { save { it.copy(nightStart = null) }; toList() })
                    }) {
                        Title(stringResource(R.string.night_title), stringResource(R.string.night_hint))
                        NightEditor(minute) { minute = it }
                    }
                }
                Panel.Then -> ThenStep(store, toList)
                Panel.StayOn -> StayOnStep(toList)
                Panel.Privacy -> Page(TOP, action = { MainButton(stringResource(R.string.back), toList) }) {
                    Title(stringResource(R.string.settings_privacy))
                    WhatItSees()
                }
                Panel.Erase -> Page(TOP, action = {
                    MainButton(stringResource(R.string.settings_erase), onErase)
                    QuietButton(stringResource(R.string.cancel), toList)
                }) { Title(stringResource(R.string.settings_erase), stringResource(R.string.settings_erase_ask)) }
            }
        }
    }
}

private const val TOP = 24

@Composable
private fun SettingsList(store: Store, open: (Panel) -> Unit, onShared: (Boolean) -> Unit, onRestart: () -> Unit, onClose: () -> Unit) {
    val res = resources()
    val plan = store.choices.plan
    Page(TOP, action = { MainButton(stringResource(R.string.back), onClose) }) {
        Title(stringResource(R.string.settings))
        LanguagePicker(Modifier.padding(top = 20.dp))
        Column(Modifier.padding(top = 20.dp)) {
            Line(stringResource(R.string.settings_limit), if (plan.goalMinutes == 0) stringResource(R.string.limit_none) else res.duration(plan.goalMinutes)) { open(Panel.Limit) }
            Line(
                stringResource(R.string.settings_night),
                plan.nightStart?.let { stringResource(R.string.settings_night_from, res.clock(it)) } ?: stringResource(R.string.settings_night_off),
            ) { open(Panel.Night) }
            Line(stringResource(R.string.settings_then), stringResource(store.choices.intention?.text ?: R.string.settings_then_none)) { open(Panel.Then) }
            SharedRow(plan.allowShared, onShared)
        }
        Column(Modifier.padding(top = 36.dp)) {
            if (StayOn.isMissing(LocalContext.current)) Line(stringResource(R.string.stay_title)) { open(Panel.StayOn) }
            Line(stringResource(R.string.settings_privacy)) { open(Panel.Privacy) }
            Line(stringResource(R.string.settings_restart), onClick = onRestart)
            Line(stringResource(R.string.settings_erase)) { open(Panel.Erase) }
        }
    }
}

@Composable
private fun Line(title: String, value: String? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = 64.dp).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Words(title, Type.option, Modifier.weight(1f).padding(end = 16.dp))
        if (value != null) Words(value, Type.body, color = Finito.colors.soft)
    }
}
