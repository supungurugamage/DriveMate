package com.drivemate.startup

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.drivemate.data.DiagLog
import com.drivemate.data.DiagnosticsRepository
import com.drivemate.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Single entry point for every startup-ish event (boot, screen on, user present, activity resume).
 * Classifies it, applies persistent duplicate prevention, then plays the greeting on the app scope
 * (so broadcast receivers can finish quickly).
 */
class StartupEventManager(
    private val context: Context,
    private val scope: CoroutineScope,
    private val repo: SettingsRepository,
    private val diag: DiagnosticsRepository,
    private val player: GreetingPlayer
) {
    private val mutex = Mutex()

    suspend fun onEvent(source: StartupSource): StartupPolicy.Decision = mutex.withLock {
        val s = repo.settings.first()
        when (source) {
            StartupSource.BOOT_COMPLETED -> diag.markBoot()
            StartupSource.SCREEN_ON, StartupSource.USER_PRESENT -> diag.markWake()
            StartupSource.APP_RESUME -> {}
        }
        val nowElapsed = SystemClock.elapsedRealtime()
        val bootId = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1).toLong()

        val decision = repo.claimGreeting(nowElapsed, bootId) { last ->
            StartupPolicy.decide(
                StartupPolicy.Input(
                    source, s.onboardingDone, s.autoGreeting, s.greetOnBoot, s.greetOnWake,
                    s.wakeCooldownMinutes * 60_000L, nowElapsed, bootId, last
                )
            )
        }
        diag.recordEvent(source, decision)
        DiagLog.add("Event ${source.name} -> ${decision.type.name}: ${if (decision.play) "PLAY" else "SKIP"} (${decision.reason})")

        if (decision.play) {
            scope.launch {
                if (!player.playGreeting()) {
                    repo.clearLastGreeting() // allow a later trigger to retry
                    DiagLog.add("Greeting failed - claim rolled back so the next event can retry")
                }
            }
        }
        decision
    }
}
