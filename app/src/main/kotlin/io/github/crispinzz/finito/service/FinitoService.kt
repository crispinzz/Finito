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
import android.view.accessibility.AccessibilityWindowInfo
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.engine.Box
import io.github.crispinzz.finito.engine.Detector
import io.github.crispinzz.finito.engine.Gatekeeper
import io.github.crispinzz.finito.engine.Moment
import io.github.crispinzz.finito.engine.Pane
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.engine.Sighting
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
    private var sighting: Sighting? = null
    private var sightedAt = 0L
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
        lookWithin(EVENT_DELAY)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED && isSwipe(event)) gate.onSwipe()
        lookWithin(EVENT_DELAY)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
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
        val (platform, screen) = currentScreen() ?: return gone()
        // Some apps send one event when they open and none when the video appears, so keep looking while one is in
        // front. A look takes a few milliseconds and the loop stops as soon as another app takes over.
        lookWithin(WATCH_DELAY)
        val seen = Detector.find(platform, screen) ?: return gone()
        if (sighting?.platform != platform) sightedAt = SystemClock.uptimeMillis()
        sighting = seen

        val now = Moment(System.currentTimeMillis(), Store.today(), LocalTime.now().toSecondOfDay() / 60)
        when (val verdict = gate.onVideos(seen, now)) {
            Verdict.Allow -> curtain.hide()
            is Verdict.End -> if (curtain.show(seen, verdict.reason, store.choices.intention)) store.addEnding(now.day)
        }
    }

    private fun gone() {
        sighting = null
        gate.onGone()
        curtain.hide()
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

    /** True when the player itself moved to another video, not when a comment list or caption scrolled. */
    private fun isSwipe(event: AccessibilityEvent): Boolean {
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
        if (!opened) performGlobalAction(GLOBAL_ACTION_BACK)
        lookWithin(EVENT_DELAY)
    }

    private companion object {
        const val EVENT_DELAY = 120L
        const val WATCH_DELAY = 700L
        const val SETTLE = 900L
    }
}
