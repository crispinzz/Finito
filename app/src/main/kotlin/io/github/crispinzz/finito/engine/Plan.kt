package io.github.crispinzz.finito.engine

import kotlin.math.roundToInt

/** How quickly the daily limit comes down from today's habit to the goal. */
enum class Pace(val days: Int) { Now(0), Week(7), TwoWeeks(14) }

/** Minutes in a day, used as "time of day" throughout. */
const val DAY_MINUTES = 24 * 60

/** Night ends at 5 in the morning, whatever time it starts. */
const val NIGHT_END = 5 * 60

/**
 * What the person agreed to.
 *
 * @property goalMinutes daily limit per app once the plan is complete. Zero means no short videos.
 * @property habitMinutes what they said they spend today, per app. Only used to ease into the goal.
 * @property nightStart minute of the day when short videos end for the night, or null for no night rule.
 */
data class Plan(
    val goalMinutes: Int = 0,
    val habitMinutes: Int = 0,
    val pace: Pace = Pace.Now,
    val startDay: Long = 0,
    val nightStart: Int? = null,
    val allowShared: Boolean = true,
) {
    /** The limit for one app on [day], in minutes. Never goes up as days pass. */
    fun limitOn(day: Long): Int {
        val elapsed = (day - startDay).coerceAtLeast(0)
        if (pace.days == 0 || elapsed >= pace.days || habitMinutes <= goalMinutes) return goalMinutes
        val left = 1f - (elapsed + 1f) / (pace.days + 1f)
        return goalMinutes + ((habitMinutes - goalMinutes) * left).roundToInt()
    }

    /** A limit chosen later, outside the plan, applies at once. */
    fun withLimit(minutes: Int) = copy(goalMinutes = minutes, pace = Pace.Now)

    fun isNight(minuteOfDay: Int): Boolean {
        val start = nightStart ?: return false
        return if (start < NIGHT_END) minuteOfDay in start until NIGHT_END
        else minuteOfDay >= start || minuteOfDay < NIGHT_END
    }
}
