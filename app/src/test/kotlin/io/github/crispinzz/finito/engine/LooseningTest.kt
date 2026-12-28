package io.github.crispinzz.finito.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LooseningTest {
    private val plan = Plan(goalMinutes = 10, nightStart = 22 * 60, allowShared = false)

    @Test fun `a higher limit is looser`() = assertTrue(Loosening.isLooser(plan, plan.copy(goalMinutes = 15)))
    @Test fun `a lower limit is not`() = assertFalse(Loosening.isLooser(plan, plan.copy(goalMinutes = 0)))
    @Test fun `a later or missing night is looser`() {
        assertTrue(Loosening.isLooser(plan, plan.copy(nightStart = 60)))
        assertTrue(Loosening.isLooser(plan, plan.copy(nightStart = null)))
        assertFalse(Loosening.isLooser(plan, plan.copy(nightStart = 21 * 60)))
    }
    @Test fun `allowing shared videos is looser`() = assertTrue(Loosening.isLooser(plan, plan.copy(allowShared = true)))
    @Test fun `no change is not looser`() = assertFalse(Loosening.isLooser(plan, plan))
}
