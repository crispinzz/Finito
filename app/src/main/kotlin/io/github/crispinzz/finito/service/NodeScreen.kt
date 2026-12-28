package io.github.crispinzz.finito.service

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import io.github.crispinzz.finito.engine.Box
import io.github.crispinzz.finito.engine.Element
import io.github.crispinzz.finito.engine.Screen

/** Lets the detector look at a real app. Labels are compared in place and never stored or logged. */
class NodeScreen(
    private val root: AccessibilityNodeInfo,
    override val width: Int,
    override val height: Int,
    private val idPrefix: String = root.packageName.toString(),
) : Screen {

    override fun withId(id: String): List<Element> = nodesWithId(id).map(::element)

    override fun withLabel(labels: Set<String>, prefix: Boolean): List<Element> =
        nodesWithLabel(labels, prefix).map(::element)

    fun nodesWithId(id: String): List<AccessibilityNodeInfo> {
        val found = root.findAccessibilityNodeInfosByViewId("$idPrefix:id/$id").orEmpty()
            .filter { it.isVisibleToUser }
        if (found.isNotEmpty()) return found
        // Compose tags have no package prefix, and the lookup above does not see them.
        return if (id.first().isUpperCase()) search { it.viewIdResourceName == id } else emptyList()
    }

    fun nodesWithLabel(labels: Set<String>, prefix: Boolean = false): List<AccessibilityNodeInfo> = search { node ->
        val label = node.contentDescription?.toString() ?: return@search false
        labels.any { if (prefix) label.startsWith(it) else label == it }
    }

    private fun search(matches: (AccessibilityNodeInfo) -> Boolean): List<AccessibilityNodeInfo> {
        val found = mutableListOf<AccessibilityNodeInfo>()
        val queue = ArrayDeque(listOf(root))
        var budget = MAX_NODES
        while (queue.isNotEmpty() && budget-- > 0) {
            val node = queue.removeFirst()
            if (node !== root && !node.isVisibleToUser) continue
            if (matches(node)) found += node
            for (i in 0 until node.childCount) node.getChild(i)?.let(queue::add)
        }
        return found
    }

    private fun element(node: AccessibilityNodeInfo): Element {
        val rect = Rect().also(node::getBoundsInScreen)
        return Element(Box(rect.left, rect.top, rect.right, rect.bottom), node.isSelected)
    }

    private companion object { const val MAX_NODES = 1200 }
}
