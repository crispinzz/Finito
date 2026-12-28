package io.github.crispinzz.finito.engine

/** Why the videos ended. The cover explains it in one line. */
enum class Ending { NoVideos, LimitReached, Night, SharedVideoOver }

sealed interface Verdict {
    data object Allow : Verdict
    data class End(val reason: Ending) : Verdict
}

/** The moment a decision is made. [day] is the local epoch day. */
data class Moment(val millis: Long, val day: Long, val minuteOfDay: Int)

/**
 * Decides, for one visit at a time, whether short videos may continue.
 * Holds no Android types and no clock, so every rule can be tested.
 */
class Gatekeeper(
    private val plan: () -> Plan,
    private val isOn: (Platform) -> Boolean,
    private val secondsUsed: (Platform, Long) -> Int,
    private val addSeconds: (Platform, Long, Int) -> Unit,
) {
    private var visit: Platform? = null
    private var sharedVideoSeen = false
    private var goneAt: Long? = null
    private var sharedOver = false
    private var lastTick = 0L
    private var carryMillis = 0L

    fun onVideos(sighting: Sighting, now: Moment): Verdict {
        val platform = sighting.platform
        val away = goneAt?.let { now.millis - it } ?: 0
        // Coming straight back to a video that already ended is the same visit, not a new video someone sent.
        if (visit != platform || away > (if (sharedOver) RETURN_MILLIS else 0)) begin(platform, now)
        goneAt = null
        if (!isOn(platform)) return Verdict.Allow

        val verdict = judge(sighting, now)
        sharedOver = verdict == Verdict.End(Ending.SharedVideoOver)
        if (verdict == Verdict.Allow) count(platform, now) else lastTick = now.millis
        return verdict
    }

    /** The person swiped to another video. */
    fun onSwipe() { sharedVideoSeen = true }

    /** Short videos are no longer on screen. */
    fun onGone(millis: Long) {
        if (goneAt == null) goneAt = millis
    }

    /** The person chose to leave through the cover, so whatever they open next is a new visit. */
    fun onLeft() { visit = null }

    private fun begin(platform: Platform, now: Moment) {
        visit = platform
        sharedVideoSeen = false
        sharedOver = false
        lastTick = now.millis
        carryMillis = 0
    }

    private fun judge(sighting: Sighting, now: Moment): Verdict {
        val plan = plan()
        val night = plan.isNight(now.minuteOfDay)
        val limit = if (night) 0 else plan.limitOn(now.day)
        if (secondsUsed(sighting.platform, now.day) < limit * 60) return Verdict.Allow

        val single = !sighting.endless && plan.allowShared
        return when {
            single && !sharedVideoSeen -> Verdict.Allow
            single -> Verdict.End(Ending.SharedVideoOver)
            night -> Verdict.End(Ending.Night)
            limit == 0 -> Verdict.End(Ending.NoVideos)
            else -> Verdict.End(Ending.LimitReached)
        }
    }

    private fun count(platform: Platform, now: Moment) {
        // A long gap means the phone slept or events stopped, not that someone kept watching.
        val elapsed = (now.millis - lastTick).coerceIn(0, MAX_GAP_MILLIS) + carryMillis
        lastTick = now.millis
        carryMillis = elapsed % 1000
        if (elapsed >= 1000) addSeconds(platform, now.day, (elapsed / 1000).toInt())
    }

    private companion object { 
        const val MAX_GAP_MILLIS = 5_000L
        const val RETURN_MILLIS = 120_000L
    }
}
