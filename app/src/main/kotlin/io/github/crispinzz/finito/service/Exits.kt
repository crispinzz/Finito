package io.github.crispinzz.finito.service

import android.view.accessibility.AccessibilityNodeInfo
import io.github.crispinzz.finito.engine.Platform

/** Where each app is still useful once its endless feed is over. */
object Exits {

    /** Opens the useful part of the app. Returns false when there is no such place on screen. */
    fun open(platform: Platform, screen: NodeScreen): Boolean {
        val node = when (platform) {
            Platform.Instagram -> screen.nodesWithId("direct_tab").firstOrNull()
            Platform.YouTube -> screen.nodesWithLabel(setOf("Início", "Home", "Inicio", "Principal")).firstOrNull()
            Platform.TikTok -> screen.nodesWithLabel(setOf("Mensagens", "Caixa de entrada", "Inbox", "Mensajes", "Bandeja de entrada"), prefix = true).firstOrNull()
            Platform.Kwai -> screen.nodesWithId("id_home_bottom_tab_message").firstOrNull()
            else -> null
        }
        return node != null && click(node)
    }

    private tailrec fun click(node: AccessibilityNodeInfo): Boolean {
        if (node.isClickable) return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        return click(node.parent ?: return false)
    }
}
