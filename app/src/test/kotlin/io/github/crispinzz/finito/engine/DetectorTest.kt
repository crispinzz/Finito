package io.github.crispinzz.finito.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Boxes and ids come from the real apps, captured with ScreenProbe on a 1268x2756 phone. */
class DetectorTest {

    private class Fake(
        private val ids: Map<String, List<Element>> = emptyMap(),
        private val labels: Map<String, Element> = emptyMap(),
    ) : Screen {
        override val width = 1268
        override val height = 2756
        override fun withId(id: String) = ids[id].orEmpty()
        override fun withLabel(labels: Set<String>, prefix: Boolean) = this.labels
            .filterKeys { key -> labels.any { if (prefix) key.startsWith(it) else key == it } }.values.toList()
    }

    private val full = Element(Box(0, 156, 1268, 2509))
    private val tab = Element(Box(300, 2522, 522, 2678))

    @Test fun `instagram home feed is left alone`() =
        assertNull(Detector.find(Platform.Instagram, Fake(mapOf("clips_tab" to listOf(tab)))))

    @Test fun `instagram reels tab is endless`() {
        val seen = Detector.find(Platform.Instagram, Fake(mapOf("clips_viewer_view_pager" to listOf(full), "clips_tab" to listOf(tab))))!!
        assertTrue(seen.endless)
        assertEquals(full.box, seen.area)
    }

    @Test fun `a reel opened from a chat is a single video`() =
        assertFalse(Detector.find(Platform.Instagram, Fake(mapOf("clips_viewer_view_pager" to listOf(full))))!!.endless)

    @Test fun `youtube shorts tab is endless only while selected`() {
        val ids = mapOf("reel_recycler" to listOf(Element(Box(0, 156, 1268, 2535))))
        assertTrue(Detector.find(Platform.YouTube, Fake(ids, mapOf("Shorts" to tab.copy(selected = true))))!!.endless)
        assertFalse(Detector.find(Platform.YouTube, Fake(ids, mapOf("Shorts" to tab)))!!.endless)
    }

    @Test fun `a short opened from a link is a single video`() {
        val ids = mapOf("reel_recycler" to listOf(Element(Box(0, 156, 1268, 2535))))
        val labels = mapOf("Shorts" to tab.copy(selected = true), "Navegar para cima" to Element(Box(0, 156, 182, 312)))
        assertFalse(Detector.find(Platform.YouTube, Fake(ids, labels))!!.endless)
    }

    @Test fun `only the shorts tab opens the feed`() {
        assertTrue(Detector.opensFeed(Platform.YouTube, "Shorts"))
        assertFalse(Detector.opensFeed(Platform.YouTube, "Início"))
        assertFalse(Detector.opensFeed(Platform.Instagram, "Shorts"))
    }

    @Test fun `tiktok and kwai feeds are found`() {
        val tiktok = Fake(mapOf("long_press_layout" to listOf(Element(Box(0, 0, 1268, 2532)))), mapOf("Para você" to tab.copy(selected = true)))
        assertTrue(Detector.find(Platform.TikTok, tiktok)!!.endless)
        val kwai = Fake(mapOf("slide_play_view_pager" to listOf(Element(Box(0, 0, 1268, 2513))), "id_home_bottom_tab_home" to listOf(tab)))
        assertTrue(Detector.find(Platform.Kwai, kwai)!!.endless)
    }

    @Test fun `a floating sticker does not hide the app below it`() {
        val app = Pane("kwai", Box(0, 0, 1268, 2756), layer = 0)
        val sticker = Pane("sticker", Box(0, 368, 337, 736), layer = 1)
        assertEquals("kwai", listOf(sticker, app).inUse(1268, 2756))
        val other = Pane("other", Box(0, 0, 1268, 2756), layer = 2)
        assertEquals("other", listOf(app, sticker, other).inUse(1268, 2756))
    }

    @Test fun `a small preview is not a player`() =
        assertNull(Detector.find(Platform.TikTok, Fake(mapOf("long_press_layout" to listOf(Element(Box(0, 700, 1268, 1500)))))))

    @Test fun `facebook is matched by label`() {
        val screen = Fake(labels = mapOf("Reels tab details" to full, "Reels, tab 2 of 6" to tab.copy(selected = true)))
        assertTrue(Detector.find(Platform.Facebook, screen)!!.endless)
    }

    @Test fun `packages map to platforms`() {
        assertEquals(Platform.X, Platform.ofPackage("com.twitter.android"))
        assertNull(Platform.ofPackage("com.whatsapp"))
    }
}
