package io.github.crispinzz.finito.engine

/**
 * Tells a finger from a player that is only loading. Both make the player report a scroll, but a finger makes it
 * report several in a row while loading makes it report one now and then.
 */
class SwipeSense {
    private var last: Long? = null

    /** Feed it the time of each scroll of the player. Returns true when they add up to a swipe. */
    fun onScroll(millis: Long): Boolean {
        val gap = last?.let { millis - it }
        // Several views report the same movement at the same instant. Those count once.
        if (gap != null && gap < SAME_MOVEMENT) return false
        last = millis
        return gap != null && gap <= BURST
    }

    fun reset() { last = null }

    private companion object {
        const val SAME_MOVEMENT = 40L
        const val BURST = 400L
    }
}
