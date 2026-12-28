package io.github.crispinzz.finito.ui.theme

import android.provider.Settings
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Black and white, always. Controls, text and the dot itself have no hue.
 * [spark] is the only colour and belongs to the animated scenes, where it marks time lost to the feed.
 */
@Immutable
data class Palette(
    val paper: Color = Color(0xFF000000),
    val ink: Color = Color(0xFFF5F5F5),
    val soft: Color = Color(0xFFA3A3A3),
    val line: Color = Color(0xFF303030),
    val dot: Color = Color(0xFFF5F5F5),
    val onDot: Color = Color(0xFF000000),
    val onDotSoft: Color = Color(0xFF474747),
    val spark: Color = Color(0xFFFF5630),
    val onSpark: Color = Color(0xFF1C0803),
    val onSparkSoft: Color = Color(0xFF4A1509),
)

private val LocalPalette = staticCompositionLocalOf { Palette() }
private val LocalCalm = staticCompositionLocalOf { false }

object Finito {
    val colors: Palette @Composable @ReadOnlyComposable get() = LocalPalette.current

    /** True when the phone is set to remove animations. Looping scenes show their final frame instead. */
    val calm: Boolean @Composable @ReadOnlyComposable get() = LocalCalm.current
}

@Composable
fun FinitoTheme(content: @Composable () -> Unit) {
    val palette = remember { Palette() }
    val resolver = LocalContext.current.contentResolver
    val calm = remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalCalm provides calm,
        LocalTextSelectionColors provides TextSelectionColors(palette.dot, palette.dot.copy(alpha = 0.3f)),
        content = content,
    )
}
