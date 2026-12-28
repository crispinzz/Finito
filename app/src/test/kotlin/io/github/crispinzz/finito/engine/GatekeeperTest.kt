package io.github.crispinzz.finito.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class GatekeeperTest {
    private var plan = Plan()
    private var on = true
    private val used = mutableMapOf<Pair<Platform, Long>, Int>()
    private val gate = Gatekeeper(
        plan = { plan },
        isOn = { on },
        secondsUsed = { p, d -> used[p to d] ?: 0 },
        addSeconds = { p, d, s -> used.merge(p to d, s, Int::plus) },
    )
    private val feed = Sighting(Platform.Instagram, Box(0, 0, 1, 1), endless = true)
    private val shared = feed.copy(endless = false)
    private fun at(seconds: Int, minute: Int = 12 * 60) = Moment(seconds * 1000L, 0, minute)

    @Test fun `no limit means the feed ends at once`() =
        assertEquals(Verdict.End(Ending.NoVideos), gate.onVideos(feed, at(0)))

    @Test fun `an app that is off is never touched`() {
        on = false
        assertEquals(Verdict.Allow, gate.onVideos(feed, at(0)))
        assertEquals(0, used.size)
    }

    @Test fun `time counts up to the limit and then ends`() {
        plan = Plan(goalMinutes = 1)
        val verdicts = (0..61).map { gate.onVideos(feed, at(it)) }
        assertEquals(Verdict.Allow, verdicts[59])
        assertEquals(Verdict.End(Ending.LimitReached), verdicts.last())
        assertEquals(60, used[Platform.Instagram to 0L])
    }

    @Test fun `a sleeping phone does not burn the limit`() {
        plan = Plan(goalMinutes = 10)
        gate.onVideos(feed, at(0))
        gate.onVideos(feed, at(3600))
        assertEquals(5, used[Platform.Instagram to 0L])
    }

    @Test fun `a shared video plays and the next one ends`() {
        assertEquals(Verdict.Allow, gate.onVideos(shared, at(0)))
        gate.onSwipe()
        assertEquals(Verdict.End(Ending.SharedVideoOver), gate.onVideos(shared, at(1)))
    }

    @Test fun `leaving resets the shared video`() {
        gate.onVideos(shared, at(0)); gate.onSwipe(); gate.onGone(1_000)
        assertEquals(Verdict.Allow, gate.onVideos(shared, at(9)))
    }

    @Test fun `shared videos can be turned off`() {
        plan = Plan(allowShared = false)
        assertEquals(Verdict.End(Ending.NoVideos), gate.onVideos(shared, at(0)))
    }

    @Test fun `night ends the feed even with time left`() {
        plan = Plan(goalMinutes = 30, nightStart = 22 * 60)
        assertEquals(Verdict.Allow, gate.onVideos(feed, at(0)))
        assertEquals(Verdict.End(Ending.Night), gate.onVideos(feed, at(1, minute = 23 * 60)))
    }

    @Test fun `coming straight back does not reopen a video that ended`() {
        gate.onVideos(shared, at(0)); gate.onSwipe(); gate.onVideos(shared, at(1))
        gate.onGone(2_000)
        assertEquals(Verdict.End(Ending.SharedVideoOver), gate.onVideos(shared, at(30)))
        gate.onGone(31_000)
        assertEquals(Verdict.Allow, gate.onVideos(shared, at(200)))
    }

    @Test fun `after leaving through the cover a new video may play`() {
        gate.onVideos(shared, at(0)); gate.onSwipe(); gate.onVideos(shared, at(1))
        gate.onGone(2_000); gate.onLeft()
        assertEquals(Verdict.Allow, gate.onVideos(shared, at(5)))
    }
}
