package io.github.crispinzz.finito.service

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.github.crispinzz.finito.data.Intention
import io.github.crispinzz.finito.data.Language
import io.github.crispinzz.finito.engine.Box
import io.github.crispinzz.finito.engine.Ending
import io.github.crispinzz.finito.engine.Sighting
import io.github.crispinzz.finito.ui.theme.FinitoTheme

/** What the curtain says. */
data class Scene(val sighting: Sighting, val reason: Ending, val intention: Intention?)

/**
 * Covers the videos and nothing else: tabs below the player stay visible and usable.
 * While it is up it holds audio focus, which is how Android asks the app behind it to go quiet.
 */
class Curtain(private val service: AccessibilityService, private val onLeave: () -> Unit) {

    private val windows = service.getSystemService(WindowManager::class.java)
    private val audio = service.getSystemService(AudioManager::class.java)
    private val quiet = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .setOnAudioFocusChangeListener { }
        .build()

    private var view: ComposeView? = null
    private var owner: Owner? = null
    private var area: Box? = null
    private var scene by mutableStateOf<Scene?>(null)

    val isUp get() = view != null

    /** Returns true when the curtain was not up before, meaning a feed just ended. */
    fun show(sighting: Sighting, reason: Ending, intention: Intention?): Boolean {
        val next = Scene(sighting, reason, intention)
        if (scene != next) scene = next
        val existing = view
        if (existing != null) {
            if (area != sighting.area) windows.updateViewLayout(existing, layout(sighting.area))
            area = sighting.area
            return false
        }
        val owner = Owner()
        val added = ComposeView(Language.wrap(service)).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent { FinitoTheme { scene?.let { CurtainContent(it, onLeave) } } }
        }
        windows.addView(added, layout(sighting.area))
        owner.start()
        this.owner = owner
        view = added
        area = sighting.area
        audio.requestAudioFocus(quiet)
        return true
    }

    fun hide() {
        val current = view ?: return
        view = null
        area = null
        scene = null
        owner?.stop()
        owner = null
        windows.removeViewImmediate(current)
        audio.abandonAudioFocusRequest(quiet)
    }

    private fun layout(area: Box) = WindowManager.LayoutParams(
        area.width, area.height, area.left, area.top,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) layoutInDisplayCutoutMode = CUTOUT_ALWAYS
        title = "Finito"
    }

    /** Compose needs a lifecycle, and a service window does not come with one. */
    private class Owner : LifecycleOwner, SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val saved = SavedStateRegistryController.create(this)
        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry get() = saved.savedStateRegistry

        init { saved.performRestore(null) }

        fun start() { registry.currentState = Lifecycle.State.RESUMED }
        fun stop() { registry.currentState = Lifecycle.State.DESTROYED }
    }

    private companion object {
        val CUTOUT_ALWAYS =
            if (android.os.Build.VERSION.SDK_INT >= 30) WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            else if (android.os.Build.VERSION.SDK_INT >= 28) WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            else 0
    }
}
