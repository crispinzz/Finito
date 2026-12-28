package io.github.crispinzz.finito.engine

/** A rectangle in screen pixels. */
data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width get() = right - left
    val height get() = bottom - top
}

/** One visible element of another app's screen, reduced to what detection needs. */
data class Element(val box: Box, val selected: Boolean = false)

/**
 * What the detector may ask about the screen. Keeping it this small is a privacy decision:
 * there is no way to read message text or captions through it.
 */
interface Screen {
    val width: Int
    val height: Int

    /** Visible elements with this view id, without the package prefix. */
    fun withId(id: String): List<Element>

    /** Visible elements whose accessibility label is, or starts with, one of [labels]. */
    fun withLabel(labels: Set<String>, prefix: Boolean = false): List<Element>
}

/** One window of the screen. Higher layers are drawn on top. */
data class Pane<T>(val content: T, val box: Box, val layer: Int)

/**
 * The window people are actually using. Apps float stickers and mini players in windows of their own,
 * and those sit above the videos, so small windows do not count.
 */
fun <T> List<Pane<T>>.inUse(screenWidth: Int, screenHeight: Int): T? =
    filter { it.box.width >= screenWidth * 0.9f && it.box.height >= screenHeight * 0.5f }.maxByOrNull { it.layer }?.content
