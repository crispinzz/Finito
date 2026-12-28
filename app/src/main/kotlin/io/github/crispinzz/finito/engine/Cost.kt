package io.github.crispinzz.finito.engine

import kotlin.math.roundToInt

/** Plain arithmetic behind the onboarding numbers. No estimates beyond what the person typed in. */
object Cost {
    /** Whole days of 24 hours that [minutesPerDay] adds up to in a year. */
    fun daysPerYear(minutesPerDay: Int): Int = (minutesPerDay * 365f / DAY_MINUTES).roundToInt()

    /** Days given back each year once the plan reaches its goal. */
    fun daysBackPerYear(minutesPerDay: Int, goalMinutesPerApp: Int, apps: Int): Int =
        daysPerYear((minutesPerDay - goalMinutesPerApp * apps).coerceAtLeast(0))
}
