package io.github.crispinzz.finito.engine

/**
 * A short video player on screen.
 *
 * @property area where the videos are, so a cover can leave the rest of the app usable.
 * @property endless true for the feed itself, false for one video opened from a chat, profile or link.
 */
data class Sighting(val platform: Platform, val area: Box, val endless: Boolean)

/** Finds short video players. Rules are per app because no two apps expose them the same way. */
object Detector {

    /** A player fills most of the screen. Previews inside a normal feed do not. */
    private const val MIN_HEIGHT = 0.55f
    private const val MIN_WIDTH = 0.9f

    fun find(platform: Platform, screen: Screen): Sighting? = when (platform) {
        Platform.Instagram -> player(platform, screen, "clips_viewer_view_pager") {
            screen.withId("clips_tab").isNotEmpty()
        }

        Platform.YouTube -> player(platform, screen, "reel_recycler") {
            // A Short opened from a link also selects the tab, but it has a way back. The tab has one too when another
            // page is open below it, which is why a tap on the tab counts as well: see [opensFeed].
            screen.withLabel(setOf("Shorts")).any(Element::selected) && screen.withLabel(YOUTUBE_BACK).isEmpty()
        }

        Platform.TikTok -> player(platform, screen, "long_press_layout") {
            screen.withLabel(TIKTOK_FEEDS).any(Element::selected)
        }

        Platform.Kwai -> player(platform, screen, "slide_play_view_pager") {
            screen.withId("id_home_bottom_tab_home").isNotEmpty()
        }

        Platform.Snapchat -> player(platform, screen, "spotlight_container") { true }
        Platform.X -> player(platform, screen, "VideoTab") { false }

        // Facebook hides its view ids, so the only stable signal is the label of the player itself.
        Platform.Facebook -> screen.withLabel(FACEBOOK_PLAYERS, prefix = true)
            .firstOrNull { it.fills(screen) }
            ?.let { Sighting(platform, it.box, screen.withLabel(FACEBOOK_TAB, prefix = true).any(Element::selected)) }
    }

    /** Whether a tap on something with this label opens the endless feed, however the app then presents it. */
    fun opensFeed(platform: Platform, label: String): Boolean = platform == Platform.YouTube && label == "Shorts"

    private inline fun player(platform: Platform, screen: Screen, id: String, endless: () -> Boolean): Sighting? {
        val element = screen.withId(id).firstOrNull { it.fills(screen) } ?: return null
        return Sighting(platform, element.box, endless())
    }

    private fun Element.fills(screen: Screen) =
        box.height >= screen.height * MIN_HEIGHT && box.width >= screen.width * MIN_WIDTH

    private val YOUTUBE_BACK = setOf("Navegar para cima", "Navigate up", "Navegar hacia arriba", "Desplazarse hacia arriba")
    private val TIKTOK_FEEDS = setOf("Para você", "For You", "Seguindo", "Following", "Amigos", "Friends", "Explorar", "Explore", "Para ti", "Siguiendo")
    private val FACEBOOK_PLAYERS = setOf("Reels tab details", "Reel details", "Detalhes da aba Reels", "Detalhes do reel", "Detalles del reel")
    private val FACEBOOK_TAB = setOf("Reels, tab", "Reels, aba", "Reels, guia", "Reels, pestaña")
}
