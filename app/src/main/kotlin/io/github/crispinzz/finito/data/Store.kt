package io.github.crispinzz.finito.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import io.github.crispinzz.finito.engine.Pace
import io.github.crispinzz.finito.engine.Plan
import io.github.crispinzz.finito.engine.Platform
import java.time.LocalDate

/** Everything the person chose. */
data class Choices(
    val onboarded: Boolean = false,
    val apps: Set<Platform> = emptySet(),
    val plan: Plan = Plan(),
    val intention: Intention? = null,
)

/**
 * The only place Finito keeps data: a private file on this phone. The app has no internet permission.
 * The screens and the accessibility service share one instance, so a change applies at once.
 */
class Store private constructor(private val prefs: SharedPreferences) {

    var choices by mutableStateOf(readChoices())
        private set

    /** Bumped on every usage change so screens showing usage redraw. */
    private var usageTick by mutableIntStateOf(0)

    fun update(change: (Choices) -> Choices) {
        val next = change(choices)
        prefs.edit {
            putBoolean("onboarded", next.onboarded)
            putStringSet("apps", next.apps.map(Platform::key).toSet())
            putString("intention", next.intention?.name)
            putInt("goal", next.plan.goalMinutes)
            putInt("habit", next.plan.habitMinutes)
            putString("pace", next.plan.pace.name)
            putLong("start", next.plan.startDay)
            putInt("night", next.plan.nightStart ?: NO_NIGHT)
            putBoolean("shared", next.plan.allowShared)
        }
        choices = next
    }

    fun secondsUsed(platform: Platform, day: Long): Int {
        usageTick
        return prefs.getInt("s:$day:${platform.key}", 0)
    }

    fun secondsUsed(day: Long): Int = Platform.entries.sumOf { secondsUsed(it, day) }

    fun addSeconds(platform: Platform, day: Long, seconds: Int) {
        val key = "s:$day:${platform.key}"
        prefs.edit { putInt(key, prefs.getInt(key, 0) + seconds) }
        usageTick++
    }

    /** How many times the feed ended on [day]. */
    fun endings(day: Long): Int {
        usageTick
        return prefs.getInt("e:$day", 0)
    }

    fun addEnding(day: Long) {
        prefs.edit { putInt("e:$day", prefs.getInt("e:$day", 0) + 1) }
        usageTick++
    }

    /** Drops usage older than [KEEP_DAYS] days. */
    fun forgetOld(today: Long) {
        val old = prefs.all.keys.filter { key ->
            (key.startsWith("s:") || key.startsWith("e:")) &&
                (key.split(':')[1].toLongOrNull() ?: 0) < today - KEEP_DAYS
        }
        if (old.isNotEmpty()) prefs.edit { old.forEach(::remove) }
    }

    fun eraseEverything() {
        prefs.edit { clear() }
        choices = Choices()
        usageTick++
    }

    private fun readChoices() = Choices(
        onboarded = prefs.getBoolean("onboarded", false),
        apps = prefs.getStringSet("apps", null).orEmpty().mapNotNull(Platform::ofKey).toSet(),
        intention = Intention.entries.firstOrNull { it.name == prefs.getString("intention", null) },
        plan = Plan(
            goalMinutes = prefs.getInt("goal", 0),
            habitMinutes = prefs.getInt("habit", 0),
            pace = Pace.entries.firstOrNull { it.name == prefs.getString("pace", null) } ?: Pace.Now,
            startDay = prefs.getLong("start", 0),
            nightStart = prefs.getInt("night", NO_NIGHT).takeIf { it != NO_NIGHT },
            allowShared = prefs.getBoolean("shared", true),
        ),
    )

    companion object {
        private const val NO_NIGHT = -1
        private const val KEEP_DAYS = 60
        private var instance: Store? = null

        fun of(context: Context): Store = instance ?: synchronized(this) {
            instance ?: Store(context.applicationContext.getSharedPreferences("finito", Context.MODE_PRIVATE))
                .also { instance = it }
        }

        fun today(): Long = LocalDate.now().toEpochDay()
    }
}
