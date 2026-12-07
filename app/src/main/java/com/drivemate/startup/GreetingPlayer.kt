package com.drivemate.startup

import com.drivemate.data.AppSettings
import com.drivemate.data.DiagLog
import com.drivemate.data.DiagnosticsRepository
import com.drivemate.data.SettingsRepository
import com.drivemate.greeting.GreetingEngine
import com.drivemate.tts.SpeechRetry
import com.drivemate.tts.TtsManager
import com.drivemate.tts.VoiceConfig
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime

class GreetingPlayer(
    private val repo: SettingsRepository,
    private val diag: DiagnosticsRepository,
    private val tts: TtsManager
) {
    /** Greeting for the current time. Returns false only when speech failed (so the claim can be rolled back). */
    suspend fun playGreeting(): Boolean {
        val s = repo.settings.first()
        val g = GreetingEngine.build(s.slots, s.personName, s.vehicleName, LocalDateTime.now())
        if (g == null) {
            DiagLog.add("Greeting skipped: the slot for this time is disabled")
            return true
        }
        return speak(g.text, s, "greeting ${g.slot.type}", markGreeting = true)
    }

    /** Voice test: speaks the greeting for the current time even if that slot is disabled. */
    suspend fun testVoice(): Boolean {
        val s = repo.settings.first()
        val g = GreetingEngine.build(s.slots, s.personName, s.vehicleName, LocalDateTime.now(), ignoreEnabled = true)
        val text = g?.text ?: "Hi ${s.personName}! This is how I sound."
        return speak(text, s, "voice test", markGreeting = false)
    }

    private suspend fun speak(text: String, s: AppSettings, label: String, markGreeting: Boolean): Boolean {
        val cfg = VoiceConfig(s.languageTag, s.preferFemale, s.voiceName, s.speechRate, s.pitch)
        diag.setTts("Initialising...")
        val r = SpeechRetry.run { attempt ->
            DiagLog.add("Speaking $label (attempt $attempt)")
            tts.speak(text, cfg)
        }
        diag.setTts(if (r.ok) "OK - ${r.message}" else "FAILED - ${r.message}")
        diag.setAudio(r.audioStatus)
        DiagLog.add("$label: ${r.message} | audio focus: ${r.audioStatus}")
        if (r.ok && markGreeting) diag.markGreetingPlayed()
        return r.ok
    }
}
