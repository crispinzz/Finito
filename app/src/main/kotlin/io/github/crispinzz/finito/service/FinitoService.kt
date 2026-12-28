package io.github.crispinzz.finito.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.engine.Box
import io.github.crispinzz.finito.engine.Detector
import io.github.crispinzz.finito.engine.Gatekeeper
import io.github.crispinzz.finito.engine.Moment
import io.github.crispinzz.finito.engine.Pane
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.engine.Sighting
import io.github.crispinzz.finito.engine.SwipeSense
import io.github.crispinzz.finito.engine.Verdict
import io.github.crispinzz.finito.engine.inUse
import java.time.LocalTime
import kotlin.math.abs

/**
 * Watches the supported networks, and only those, for short video players.
 * Android delivers no events from any other app because [onServiceConnected] limits the package list.
 */
class FinitoService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val lookTask = Runnable { look() }
    private lateinit var store: Store
    private lateinit var gate: Gatekeeper
    private lateinit var curtain: Curtain
    private val swipes = SwipeSense()
    private var sighting: Sighting? = null
    private var sightedAt = 0L
    /** Kept for a while after the player leaves the screen, in case it comes back as a miniature. */
    private var lastSeen: Sighting? = null
    private var lastSeenAt = 0L
    private var leaving = false
    private var feedTappedAt = -FEED_OPENS
    /** The feed was opened by its own tab, so it is endless even if the app shows it like a single video. */
    private var inFeed = false
    private var listening = false
    /** When the next look is due, or null when none is planned. */
    private var lookAt: Long? = null

    /** Unlocking brings an app back without any event from it. */
    private val unlocked = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = lookWithin(EVENT_DELAY)
    }

    override fun onServiceConnected() {
        store = Store.of(this)
        store.forgetOld(Store.today())
        gate = Gatekeeper(
            plan = { store.choices.plan },
            isOn = { it in store.choices.apps },
            secondsUsed = store::secondsUsed,
            addSeconds = store::addSeconds,
        )
        curtain = Curtain(this, onLeave = ::leave)
        serviceInfo = serviceInfo.apply {
            packageNames = Platform.entries.flatMap(Platform::packages).toTypedArray()
            flags = flags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        if (!listening) {
            registerReceiver(unlocked, IntentFilter(Intent.ACTION_USER_PRESENT).apply { addAction(Intent.ACTION_SCREEN_ON) })
            listening = true
        }
        running = true
        lookWithin(EVENT_DELAY)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED && movesPlayer(event) && swipes.onScroll(event.eventTime)) gate.onSwipe()
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_CLICKED && tapsFeed(event)) feedTappedAt = SystemClock.uptimeMillis()
        lookWithin(EVENT_DELAY)
    }

    private fun tapsFeed(event: AccessibilityEvent): Boolean {
        val platform = Platform.ofPackage(event.packageName) ?: return false
        return Detector.opensFeed(platform, event.contentDescription?.toString() ?: return false)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(lookTask)
        if (listening) unregisterReceiver(unlocked)
        if (::curtain.isInitialized) curtain.hide()
        super.onDestroy()
    }

    /** Looks again soon. Many events arrive per second, so an earlier look that is already planned wins. */
    private fun lookWithin(delay: Long) {
        val at = SystemClock.uptimeMillis() + delay
        if (lookAt?.let { it <= at } == true) return
        handler.removeCallbacks(lookTask)
        lookAt = at
        handler.postAtTime(lookTask, at)
    }

    private fun look() {
        lookAt = null
        val (platform, screen) = currentScreen() ?: return if (inMiniature()) Unit else gone()
        // Some apps send one event when they open and none when the video appears, so keep looking while one is in
        // front. A look takes a few milliseconds and the loop stops as soon as another app takes over.
        lookWithin(WATCH_DELAY)
        val found = Detector.find(platform, screen)
        if (found == null) {
            if (lastSeen?.platform != platform) { if (inMiniature()) return } else lastSeen = null // Its ordinary videos may shrink freely.
            return gone()
        }
        if (sighting?.platform != platform) inFeed = false
        if (SystemClock.uptimeMillis() - feedTappedAt < FEED_OPENS) inFeed = true
        val seen = if (inFeed) found.copy(endless = true) else found
        lastSeen = seen
        lastSeenAt = SystemClock.uptimeMillis()
        if (sighting?.platform != platform) sightedAt = SystemClock.uptimeMillis()
        sighting = seen

        val now = now()
        when (val verdict = gate.onVideos(seen, now)) {
            Verdict.Allow -> curtain.hide()
            is Verdict.End -> if (curtain.show(seen, verdict.reason, store.choices.intention)) store.addEnding(now.day)
        }
    }

    private fun now() = Moment(System.currentTimeMillis(), Store.today(), LocalTime.now().toSecondOfDay() / 60)

    private fun gone() {
        sighting = null
        swipes.reset()
        gate.onGone(System.currentTimeMillis())
        curtain.hide()
    }

    /**
     * A feed that shrinks into a miniature is still the feed: it counts time and it ends. Miniatures of other videos
     * are none of our business, so this only follows a player that was on screen a moment ago.
     */
    private fun inMiniature(): Boolean {
        val feed = lastSeen ?: return false
        val root = windows.filter { it.isInPictureInPictureMode }.firstNotNullOfOrNull { window ->
            window.root?.takeIf { Platform.ofPackage(it.packageName) == feed.platform }
        }
        if (root == null) {
            // The miniature takes a moment to appear after the app leaves the screen.
            if (SystemClock.uptimeMillis() - lastSeenAt > MINIATURE_WAIT) lastSeen = null else lookWithin(MINIATURE_DELAY)
            return false
        }
        lastSeenAt = SystemClock.uptimeMillis()
        leaving = false // Going back only shrank the feed.
        sighting = null
        curtain.hide()
        if (gate.onVideos(feed, now()) is Verdict.End) root.performAction(AccessibilityNodeInfo.ACTION_DISMISS)
        lookWithin(WATCH_DELAY)
        return true
    }

    private fun currentScreen(): Pair<Platform, NodeScreen>? {
        val size = resources.displayMetrics
        val window = windows
            .filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION && !it.isInPictureInPictureMode }
            .map { Pane(it, Rect().also(it::getBoundsInScreen).toBox(), it.layer) }
            .inUse(size.widthPixels, size.heightPixels) ?: return null
        val root = window.root ?: return null
        val platform = Platform.ofPackage(root.packageName) ?: return null
        return platform to NodeScreen(root, size.widthPixels, size.heightPixels, platform.idPrefix ?: root.packageName.toString())
    }

    /** True when the player itself scrolled, not a comment list or caption. */
    private fun movesPlayer(event: AccessibilityEvent): Boolean {
        val player = sighting?.area ?: return false
        // Players report a scroll while they are being laid out.
        if (SystemClock.uptimeMillis() - sightedAt < SETTLE) return false
        val rect = Rect().also { (event.source ?: return false).getBoundsInScreen(it) }
        return rect.toBox().isAlmost(player)
    }

    private fun Rect.toBox() = Box(left, top, right, bottom)

    private fun Box.isAlmost(other: Box) =
        abs(top - other.top) < other.height / 10 && abs(bottom - other.bottom) < other.height / 10

    private fun leave() {
        val seen = sighting
        val screen = currentScreen()?.second
        val opened = seen != null && seen.endless && screen != null && Exits.open(seen.platform, screen)
        if (!opened) {
            leaving = true
            performGlobalAction(GLOBAL_ACTION_BACK)
            // Going back can land on another video. Leaving must always work, so the next step is the home screen.
            handler.postDelayed({ 
                if (curtain.isUp) performGlobalAction(GLOBAL_ACTION_HOME) else if (leaving) gate.onLeft()
                leaving = false
            }, LEAVE_PATIENCE)
        }
        lookWithin(EVENT_DELAY)
    }

    companion object {
        /** The switch in Android's settings can stay on after the service was stopped, so screens check this too. */
        var running by mutableStateOf(false)
            private set

        private const val EVENT_DELAY = 120L
        private const val WATCH_DELAY = 700L
        private const val SETTLE = 900L
        private const val FEED_OPENS = 4_000L
        private const val MINIATURE_DELAY = 250L
        private const val MINIATURE_WAIT = 4_000L
        private const val LEAVE_PATIENCE = 1_300L
    }
}
