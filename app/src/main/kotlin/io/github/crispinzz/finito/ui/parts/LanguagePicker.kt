package io.github.crispinzz.finito.ui.parts

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.crispinzz.finito.data.Language
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.Type
import io.github.crispinzz.finito.ui.theme.Words

/** All three languages in sight, one tap away. */
@Composable
fun LanguagePicker(modifier: Modifier = Modifier) {
    val activity: Activity? = LocalActivity.current
    val current = activity?.let(Language::current)
    Row(modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Language.entries.forEach { language ->
            val on = language == current
            Row(
                Modifier
                    .choose(on, Role.RadioButton) {
                        if (activity != null && !on) { Language.save(activity, language); activity.recreate() }
                    }
                    .border(1.5.dp, if (on) Finito.colors.ink else Color.Transparent, CircleShape)
                    .heightIn(min = 48.dp)
                    .padding(start = 9.dp, end = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.size(22.dp).clip(CircleShape)) { flag(language) }
                Words(
                    language.label, Type.small, Modifier.padding(start = 8.dp),
                    color = if (on) Finito.colors.ink else Finito.colors.soft, maxLines = 1,
                )
            }
        }
    }
}

private fun DrawScope.flag(language: Language) = when (language) {
    Language.Portuguese -> {
        val (w, h) = size
        drawRect(Color(0xFF009739))
        drawPath(
            Path().apply { moveTo(w * 0.08f, h / 2); lineTo(w / 2, h * 0.16f); lineTo(w * 0.92f, h / 2); lineTo(w / 2, h * 0.84f); close() },
            Color(0xFFFEDD00),
        )
        drawCircle(Color(0xFF012169), w * 0.18f)
    }
    Language.English -> {
        val stripe = size.height / 7
        drawRect(Color.White)
        for (i in 0..6 step 2) drawRect(Color(0xFFB31942), Offset(0f, i * stripe), Size(size.width, stripe))
        drawRect(Color(0xFF0A3161), size = Size(size.width * 0.52f, stripe * 4))
        for (x in 1..3) for (y in 1..2) drawCircle(Color.White, size.width * 0.028f, Offset(size.width * (0.06f + x * 0.115f), stripe * (0.45f + y * 1.15f)))
    }
    Language.Spanish -> {
        drawRect(Color(0xFFAA151B))
        drawRect(Color(0xFFF1BF00), Offset(0f, size.height / 4), Size(size.width, size.height / 2))
    }
}
