package io.github.crispinzz.finito.engine

/**
 * Tightening a rule is instant. Loosening one takes a deliberate pause, because the person asking
 * mid-scroll is not in the state of mind of the person who set it.
 */
object Loosening {
    fun isLooser(before: Plan, after: Plan): Boolean =
        after.goalMinutes > before.goalMinutes ||
            after.pace.days > before.pace.days ||
            (after.allowShared && !before.allowShared) ||
            nightLength(after) < nightLength(before)

    private fun nightLength(plan: Plan): Int = plan.nightStart?.let { (NIGHT_END - it).mod(DAY_MINUTES) } ?: 0
}
