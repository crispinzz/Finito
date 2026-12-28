package io.github.crispinzz.finito.service

import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Process

/**
 * Xiaomi phones end background apps, for instance when the screen locks, and only bring back the ones allowed to
 * start on their own. Without that the accessibility switch stays on with nothing behind it.
 */
object StayOn {
    private const val AUTO_START = 10008
    private val screen = ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")

    /** True when this phone has the restriction and it is known, or likely, to apply to Finito. */
    fun isMissing(context: Context): Boolean = exists(context) && isAllowed(context) != true

    /** Null when the phone does not say. */
    fun isAllowed(context: Context): Boolean? = try {
        // The only way to ask. It is not public, so any failure just means "unknown".
        val check = AppOpsManager::class.java.getMethod("checkOpNoThrow", Int::class.java, Int::class.java, String::class.java)
        val mode = check.invoke(context.getSystemService(AppOpsManager::class.java), AUTO_START, Process.myUid(), context.packageName)
        mode == AppOpsManager.MODE_ALLOWED
    } catch (_: ReflectiveOperationException) { null } catch (_: RuntimeException) { null }

    fun openSettings(context: Context) {
        try {
            context.startActivity(Intent().setComponent(screen).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) { Access.openAppInfo(context) } catch (_: SecurityException) { Access.openAppInfo(context) }
    }

    private fun exists(context: Context) =
        context.packageManager.resolveActivity(Intent().setComponent(screen), 0) != null
}
