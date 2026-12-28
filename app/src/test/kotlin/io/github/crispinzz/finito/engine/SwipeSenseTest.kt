package io.github.crispinzz.finito.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Times come from YouTube on a real phone, in milliseconds. */
class SwipeSenseTest {
    private val sense = SwipeSense()

    @Test fun `loading a video is not a swipe`() =
        assertFalse(listOf(17_340L, 19_064, 19_065, 19_066).any(sense::onScroll))

    @Test fun `a finger is a swipe`() =
        assertTrue(listOf(22_469L, 22_470, 22_595, 22_597, 22_713, 22_714).any(sense::onScroll))

    @Test fun `a scroll before leaving does not count later`() {
        sense.onScroll(1_000)
        sense.reset()
        assertFalse(sense.onScroll(1_200))
    }
}
