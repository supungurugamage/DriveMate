package com.drivemate

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.drivemate.data.DiagLog
import com.drivemate.data.DiagnosticsRepository
import com.drivemate.data.SettingsRepository
import com.drivemate.startup.GreetingPlayer
import com.drivemate.startup.StartupEventManager
import com.drivemate.startup.StartupSource
import com.drivemate.tts.TtsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Manual dependency wiring (no DI framework needed for an app this size). */
class DriveMateApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settingsRepo by lazy { SettingsRepository(this) }
    val diagRepo by lazy { DiagnosticsRepository(this) }
    val ttsManager by lazy { TtsManager(this) }
    val greetingPlayer by lazy { GreetingPlayer(settingsRepo, diagRepo, ttsManager) }
    val startupManager by lazy { StartupEventManager(this, appScope, settingsRepo, diagRepo, greetingPlayer) }

    /** SCREEN_ON / USER_PRESENT cannot be declared in the manifest, so this lives only as long as the process. */
    private val wakeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val source = when (intent.action) {
                Intent.ACTION_SCREEN_ON -> StartupSource.SCREEN_ON
                Intent.ACTION_USER_PRESENT -> StartupSource.USER_PRESENT
                else -> return
            }
            val pending = goAsync()
            appScope.launch {
                try { startupManager.onEvent(source) } finally { pending.finish() }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        DiagLog.init(this)
        DiagLog.add("Process started")
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(this, wakeReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }
}
