package io.github.crispinzz.finito.service

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings

/** The accessibility switch, which only the person can turn on. */
object Access {
    fun isOn(context: Context): Boolean {
        val mine = ComponentName(context, FinitoService::class.java)
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            .orEmpty().split(':').any { ComponentName.unflattenFromString(it) == mine }
    }

    fun openSettings(context: Context) = context.startActivity(
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )

    /** Android 13 and later can lock the switch of an app installed outside a store. Android does not let the app ask if it did. */
    fun mayBeRestricted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        return try {
            context.packageManager.getInstallSourceInfo(context.packageName).packageSource != PackageInstaller.PACKAGE_SOURCE_STORE
        } catch (_: PackageManager.NameNotFoundException) { true }
    }

    /** Where the person allows restricted settings. The option only shows up after the locked switch was tapped once. */
    fun openAppInfo(context: Context) = context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )

    fun openApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return try { context.startActivity(intent); true } catch (_: ActivityNotFoundException) { false }
    }
}
