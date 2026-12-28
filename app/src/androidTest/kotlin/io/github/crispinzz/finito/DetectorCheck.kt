package io.github.crispinzz.finito

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.UiAutomation
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.crispinzz.finito.engine.Detector
import io.github.crispinzz.finito.engine.Platform
import io.github.crispinzz.finito.service.NodeScreen
import org.junit.Test
import org.junit.runner.RunWith

/** Runs the real detector on whatever app is on screen and prints what it sees, and how long looking took. */
@RunWith(AndroidJUnit4::class)
class DetectorCheck {

    @Test
    fun look() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val automation = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        automation.serviceInfo = automation.serviceInfo.apply {
            flags = flags or
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        Thread.sleep(400)
        val size = instrumentation.targetContext.resources.displayMetrics
        val out = StringBuilder("\nscreen ${size.widthPixels}x${size.heightPixels}\n")
        for (window in automation.windows) {
            val bounds = Rect().also(window::getBoundsInScreen)
            val root = window.root
            out.append("window layer=${window.layer} type=${window.type} ${bounds.toShortString()} ${root?.packageName}")
            if (window.isInPictureInPictureMode) out.append(" miniature, actions=${root?.actionList?.map { it.id to it.label }}")
            out.append('\n')
            val platform = Platform.ofPackage(root?.packageName) ?: continue
            val screen = NodeScreen(root!!, size.widthPixels, size.heightPixels, platform.idPrefix ?: root.packageName.toString())
            val start = SystemClock.elapsedRealtime()
            val sighting = Detector.find(platform, screen)
            out.append("  $sighting in ${SystemClock.elapsedRealtime() - start} ms\n")
        }
        instrumentation.sendStatus(0, Bundle().apply { putString("stream", out.toString()) })
    }
}
