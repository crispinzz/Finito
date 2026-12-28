package io.github.crispinzz.finito.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.ui.parts.HoldDot
import io.github.crispinzz.finito.ui.parts.QuietButton
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words

private const val PAUSE_SECONDS = 8f

/** The pause before loosening a rule. */
@Composable
fun LoosenGate(onLoosen: () -> Unit, onKeep: () -> Unit) {
    BackHandler(onBack = onKeep)
    Column(
        Modifier.fillMaxSize().background(Finito.colors.paper).statusBarsPadding().navigationBarsPadding()
            .padding(start = 28.dp, end = 28.dp, top = 76.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column {
            Words(stringResource(R.string.loosen_title), Type.display)
            Words(stringResource(R.string.loosen_body), Type.body, Modifier.padding(top = 16.dp), color = Finito.colors.soft)
        }
        Box(Modifier.weight(1f), Alignment.Center) { HoldDot(PAUSE_SECONDS, stringResource(R.string.loosen_hold), onLoosen) }
        Words(stringResource(R.string.loosen_hold), Type.small, Modifier.padding(bottom = 20.dp), color = Finito.colors.soft)
        QuietButton(stringResource(R.string.loosen_keep), onKeep, color = Finito.colors.ink)
    }
}
