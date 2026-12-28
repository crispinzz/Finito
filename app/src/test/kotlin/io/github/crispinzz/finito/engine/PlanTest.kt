package io.github.crispinzz.finito.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanTest {
    @Test fun `starting now applies the goal at once`() = assertEquals(5, Plan(goalMinutes = 5, habitMinutes = 90).limitOn(0))

    @Test fun `easing in goes down every day and lands on the goal`() {
        val plan = Plan(goalMinutes = 0, habitMinutes = 80, pace = Pace.Week, startDay = 100)
        val limits = (100L..108L).map(plan::limitOn)
        assertEquals(limits.sortedDescending(), limits)
        assertTrue(limits.first() in 1 until 80)
        assertEquals(0, limits[7])
    }

    @Test fun `a goal above the habit is just the goal`() =
        assertEquals(20, Plan(goalMinutes = 20, habitMinutes = 10, pace = Pace.TwoWeeks).limitOn(0))

    @Test fun `a limit chosen later applies at once`() {
        val easing = Plan(goalMinutes = 0, habitMinutes = 80, pace = Pace.TwoWeeks)
        assertEquals(5, easing.withLimit(5).limitOn(0))
    }

    @Test fun `night crosses midnight`() {
        val plan = Plan(nightStart = 22 * 60)
        assertTrue(plan.isNight(23 * 60))
        assertTrue(plan.isNight(2 * 60))
        assertFalse(plan.isNight(NIGHT_END))
        assertFalse(plan.isNight(21 * 60 + 59))
    }

    @Test fun `night can start after midnight`() {
        val plan = Plan(nightStart = 60)
        assertFalse(plan.isNight(30))
        assertFalse(plan.isNight(23 * 60))
        assertTrue(plan.isNight(90))
    }

    @Test fun `no night rule means never night`() = assertFalse(Plan().isNight(0))

    @Test fun `yearly cost is plain arithmetic`() {
        assertEquals(61, Cost.daysPerYear(4 * 60))
        assertEquals(0, Cost.daysBackPerYear(minutesPerDay = 10, goalMinutesPerApp = 20, apps = 2))
    }
}
