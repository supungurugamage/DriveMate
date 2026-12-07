package com.drivemate

import com.drivemate.tts.SpeakResult
import com.drivemate.tts.SpeechRetry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class SpeechRetryTest {
    @Test fun recovers_when_tts_becomes_ready_late() = runTest {
        var calls = 0
        val r = SpeechRetry.run { calls++; if (calls < 3) SpeakResult(false, "TTS not ready") else SpeakResult(true, "ok") }
        assertTrue(r.ok); assertEquals(3, calls)
    }
    @Test fun gives_up_after_three_failures() = runTest {
        var calls = 0
        val r = SpeechRetry.run { calls++; SpeakResult(false, "engine missing") }
        assertFalse(r.ok); assertEquals(3, calls); assertTrue(r.message.contains("gave up"))
    }
    @Test fun first_try_success_has_no_retry() = runTest {
        var calls = 0
        assertTrue(SpeechRetry.run { calls++; SpeakResult(true, "ok") }.ok); assertEquals(1, calls)
    }
}
