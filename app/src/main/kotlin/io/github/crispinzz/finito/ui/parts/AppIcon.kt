package io.github.crispinzz.finito.ui.parts

import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words

fun PackageManager.installed(platform: Platform): String? = platform.packages.firstOrNull { name ->
    try { getApplicationInfo(name, 0).enabled } catch (_: PackageManager.NameNotFoundException) { false }
}

/** The icon the person already knows from their own phone, or a plain letter when the app is not there. */
@Composable
fun AppIcon(platform: Platform, size: Dp = 46.dp, modifier: Modifier = Modifier) {
    val packages = LocalContext.current.packageManager
    val icon = remember(platform) {
        packages.installed(platform)?.let { packages.getApplicationIcon(it).toBitmap(144, 144).asImageBitmap() }
    }
    val shape = RoundedCornerShape(size * 0.28f)
    if (icon != null) Image(icon, null, modifier.size(size).clip(shape))
    else Box(modifier.size(size).clip(shape).background(Finito.colors.line), Alignment.Center) {
        Words(platform.label.take(1), Type.option, color = Finito.colors.soft)
    }
}
