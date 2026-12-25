package gita.pause.app

import android.app.Activity
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.provider.Settings
import gita.pause.features.testscreen.SwitchesOn

/** Reads Android's switches for our app, and opens the pages where the user can change them. */
class PhoneSwitches(private val activity: Activity) {

    private val ourApp = Uri.fromParts("package", activity.packageName, null)
    private val appInfo = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, ourApp)

    fun read() = SwitchesOn(
        usageAccess = usageAccessOn(),
        displayOverApps = Settings.canDrawOverlays(activity),
        notifications = activity.getSystemService(NotificationManager::class.java).areNotificationsEnabled(),
    )

    /** Newer Android versions open our own page. Older ones only know the list of all apps. */
    fun openUsageAccess() = openFirst(
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, ourApp),
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS),
    )

    fun openDisplayOverApps() = openFirst(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, ourApp))

    fun openNotifications() = openFirst(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName),
    )

    fun openBattery() = openFirst(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))

    fun openAppInfo() = openFirst(appInfo)

    // The newer name of this check does the same thing and is missing before Android 10.
    @Suppress("DEPRECATION")
    private fun usageAccessOn(): Boolean {
        val checks = activity.getSystemService(AppOpsManager::class.java)
        val answer = checks.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), activity.packageName)
        return answer == AppOpsManager.MODE_ALLOWED
    }

    /** Some phones leave a page out. App info exists on every phone, so it comes last. */
    private fun openFirst(vararg pages: Intent) {
        for (page in listOf(*pages, appInfo)) {
            try {
                return activity.startActivity(page)
            } catch (_: ActivityNotFoundException) {
                continue
            }
        }
    }
}
