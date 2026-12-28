package io.github.crispinzz.finito

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.UiAutomation
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prints the structure of whatever app is on screen, so detection rules can be written against real apps.
 * Unlike `uiautomator dump`, it does not wait for the screen to be idle, so it works while a video plays.
 *
 * Node text is never printed. Descriptions are printed only for short controls such as tabs and buttons.
 */
@RunWith(AndroidJUnit4::class)
class ScreenProbe {

    @Test
    fun dump() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val automation = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        automation.serviceInfo = automation.serviceInfo.apply {
            flags = flags or
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        Thread.sleep(400)
        val out = StringBuilder("\n")
        val root = automation.rootInActiveWindow
        if (root == null) out.append("no active window\n") else {
            app = root.packageName.toString()
            out.append("package $app\n")
            walk(root, 0, out)
        }
        instrumentation.sendStatus(0, Bundle().apply { putString("stream", out.toString()) })
    }

    /** Ids are shown whole when their prefix is not the app's own package, since lookups need it. */
    private var app = ""

    private fun walk(node: AccessibilityNodeInfo, depth: Int, out: StringBuilder) {
        val id = node.viewIdResourceName?.removePrefix("$app:id/")
        val description = node.contentDescription?.toString()
            ?.takeIf { it.length <= 28 && (node.isClickable || node.isSelected) }
        val flags = buildString {
            if (node.isSelected) append('S')
            if (node.isScrollable) append('R')
            if (!node.isVisibleToUser) append('h')
        }
        if (id != null || description != null || flags.any { it != 'h' }) {
            val bounds = Rect().also(node::getBoundsInScreen)
            out.append(" ".repeat(depth.coerceAtMost(30)))
                .append(id ?: "-").append(" | ")
                .append(node.className?.toString()?.substringAfterLast('.')).append(' ')
                .append(flags).append(' ').append(bounds.toShortString())
            if (description != null) out.append(" \"").append(description).append('"')
            out.append('\n')
        }
        for (i in 0 until node.childCount) node.getChild(i)?.let { walk(it, depth + 1, out) }
    }
}
