package com.drivemate.tts

import kotlinx.coroutines.delay

data class SpeakResult(val ok: Boolean, val message: String, val audioStatus: String = "n/a")

/** TTS engines are often not ready right after boot/wake, so retry a few times. */
object SpeechRetry {
    suspend fun run(attempts: Int = 3, delayMs: Long = 2500, action: suspend (attempt: Int) -> SpeakResult): SpeakResult {
        var last = SpeakResult(false, "not attempted")
        for (n in 1..attempts) {
            last = action(n)
            if (last.ok) return last.copy(message = if (n > 1) "${last.message} (attempt $n)" else last.message)
            if (n < attempts) delay(delayMs)
        }
        return last.copy(message = "${last.message} - gave up after $attempts attempts")
    }
}
