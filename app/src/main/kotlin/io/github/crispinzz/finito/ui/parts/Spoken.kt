package io.github.crispinzz.finito.ui.parts

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import io.github.crispinzz.finito.R
import io.github.crispinzz.finito.engine.DAY_MINUTES

/** "45 min", "2h", "2h30". */
fun Resources.duration(minutes: Int): String = when {
    minutes < 60 -> getString(R.string.minutes, minutes)
    minutes % 60 == 0 -> getString(R.string.hours, minutes / 60)
    else -> getString(R.string.hours_minutes, minutes / 60, minutes % 60)
}

/** "22h30" in Portuguese, "22:30" elsewhere, for a minute of the day. */
fun Resources.clock(minuteOfDay: Int): String {
    val m = minuteOfDay.mod(DAY_MINUTES)
    return if (m % 60 == 0) getString(R.string.clock_hour, m / 60) else getString(R.string.clock, m / 60, m % 60)
}

/** "A, B e C". */
fun Resources.sentenceList(items: List<String>): String =
    if (items.size < 2) items.joinToString() else items.dropLast(1).joinToString() + getString(R.string.list_and) + items.last()

/** Resources that recompose when language or font size changes. */
@Composable
fun resources(): Resources {
    LocalConfiguration.current
    return LocalContext.current.resources
}
