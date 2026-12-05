package com.drivemate.startup

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.drivemate.MainActivity
import com.drivemate.R
import com.drivemate.data.DiagLog

/**
 * Android 10+ blocks most background activity launches, and many head units add their own rules.
 * We try a direct launch AND post a tap-to-open notification (cancelled by MainActivity if it opens).
 */
object DashboardLauncher {
    const val NOTIFICATION_ID = 4101
    private const val CHANNEL = "dashboard"

    fun launch(context: Context) {
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
            DiagLog.add("Dashboard launch requested (may be blocked silently by Android/head unit)")
        } catch (e: Exception) {
            DiagLog.add("Dashboard launch blocked: ${e.javaClass.simpleName}")
        }
        postFallbackNotification(context, intent)
    }

    private fun postFallbackNotification(context: Context, intent: Intent) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            DiagLog.add("Notification fallback skipped: permission not granted")
            return
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Dashboard", NotificationManager.IMPORTANCE_HIGH))
        val pi = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("DriveMate is ready")
            .setContentText("Tap to open the dashboard")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setTimeoutAfter(120_000)
            .build()
        nm.notify(NOTIFICATION_ID, n)
    }

    fun cancel(context: Context) {
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTIFICATION_ID)
    }
}
