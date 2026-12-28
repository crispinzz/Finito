package io.github.crispinzz.finito.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.engine.Box
import io.github.crispinzz.finito.engine.Detector
import io.github.crispinzz.finito.engine.Gatekeeper
import io.github.crispinzz.finito.engine.Moment
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.engine.Sighting
import io.github.crispinzz.finito.engine.Verdict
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
    private var sighting: Sighting? = null
    private var sightedAt = 0L
    /** When the next look is due, or null when none is planned. */
    private var lookAt: Long? = null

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
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED && isSwipe(event)) gate.onSwipe()
        lookWithin(EVENT_DELAY)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(lookTask)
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
        val (platform, screen) = currentScreen() ?: return gone()
        val seen = Detector.find(platform, screen) ?: return gone()
        if (sighting?.platform != platform) sightedAt = SystemClock.uptimeMillis()
        sighting = seen

        val now = Moment(System.currentTimeMillis(), Store.today(), LocalTime.now().toSecondOfDay() / 60)
        when (val verdict = gate.onVideos(seen, now)) {
            Verdict.Allow -> curtain.hide()
            is Verdict.End -> if (curtain.show(seen, verdict.reason, store.choices.intention)) store.addEnding(now.day)
        }
        // Nothing tells us when someone leaves for an app we do not listen to, so keep checking while videos are up.
        lookWithin(WATCH_DELAY)
    }

    private fun gone() {
        sighting = null
        gate.onGone()
        curtain.hide()
    }

    private fun currentScreen(): Pair<Platform, NodeScreen>? {
        val window = windows
            .filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION && !it.isInPictureInPictureMode }
            .maxByOrNull { it.layer } ?: return null
        val root = window.root ?: return null
        val platform = Platform.ofPackage(root.packageName) ?: return null
        val size = resources.displayMetrics
        return platform to NodeScreen(root, size.widthPixels, size.heightPixels)
    }

    /** True when the player itself moved to another video, not when a comment list or caption scrolled. */
    private fun isSwipe(event: AccessibilityEvent): Boolean {
        val player = sighting?.area ?: return false
        // Players report a scroll while they are being laid out.
        if (SystemClock.uptimeMillis() - sightedAt < SETTLE) return false
        val rect = Rect().also { (event.source ?: return false).getBoundsInScreen(it) }
        return Box(rect.left, rect.top, rect.right, rect.bottom).isAlmost(player)
    }

    private fun Box.isAlmost(other: Box) =
        abs(top - other.top) < other.height / 10 && abs(bottom - other.bottom) < other.height / 10

    private fun leave() {
        val seen = sighting
        val screen = currentScreen()?.second
        val opened = seen != null && seen.endless && screen != null && Exits.open(seen.platform, screen)
        if (!opened) performGlobalAction(GLOBAL_ACTION_BACK)
        lookWithin(EVENT_DELAY)
    }

    private companion object {
        const val EVENT_DELAY = 120L
        const val WATCH_DELAY = 700L
        const val SETTLE = 900L
    }
}
