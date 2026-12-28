package io.github.crispinzz.finito.service

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.engine.Ending
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.ui.parts.MainButton
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Motion
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words
import kotlin.math.hypot

/** The dot opens from the middle until it covers the video. Then it says what the person said they would do. */
@Composable
fun CurtainContent(scene: Scene, onLeave: () -> Unit) {
    val cover = remember { Animatable(0f) }
    val words = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        cover.animateTo(1f, Motion.settle(620))
    }
    LaunchedEffect(Unit) { words.animateTo(1f, Motion.settle(700, delay = 260)) }
    val colors = Finito.colors
    val platform = scene.sighting.platform

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val reach = hypot(size.width / 2, size.height / 2)
            drawCircle(colors.paper, reach * cover.value, Offset(size.width / 2, size.height / 2))
        }
        Column(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = words.value
                    translationY = (1 - words.value) * 28.dp.toPx()
                }
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.padding(top = 56.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Words(stringResource(scene.reason.title()), Type.display, color = colors.ink)
                Words(stringResource(scene.reason.detail(), platform.label), Type.body, color = colors.soft)
            }
            Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
                if (scene.intention != null) {
                    Words(stringResource(R.string.curtain_intention, stringResource(scene.intention.text)), Type.title, color = colors.ink)
                }
                MainButton(
                    stringResource(if (scene.sighting.endless) platform.exitLabel() else R.string.curtain_back),
                    onLeave,
                )
            }
        }
    }
}

private fun Ending.title() = when (this) {
    Ending.NoVideos -> R.string.end_none_title
    Ending.LimitReached -> R.string.end_limit_title
    Ending.Night -> R.string.end_night_title
    Ending.SharedVideoOver -> R.string.end_shared_title
}

private fun Ending.detail() = when (this) {
    Ending.NoVideos -> R.string.end_none_detail
    Ending.LimitReached -> R.string.end_limit_detail
    Ending.Night -> R.string.end_night_detail
    Ending.SharedVideoOver -> R.string.end_shared_detail
}

private fun Platform.exitLabel() = when (this) {
    Platform.Instagram, Platform.TikTok, Platform.Kwai -> R.string.exit_messages
    Platform.YouTube -> R.string.exit_home
    else -> R.string.exit_leave
}
