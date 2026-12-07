package com.drivemate.startup

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.drivemate.DriveMateApp
import com.drivemate.data.DiagLog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as DriveMateApp
        val pending = goAsync()
        app.appScope.launch {
            try {
                DiagLog.add("BOOT_COMPLETED received")
                app.startupManager.onEvent(StartupSource.BOOT_COMPLETED)
                val s = app.settingsRepo.settings.first()
                if (s.onboardingDone && s.openDashboardOnBoot) DashboardLauncher.launch(app)
            } finally {
                pending.finish()
            }
        }
    }
}
