package com.drivemate

import android.media.AudioManager
import com.drivemate.tts.AudioFocusStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioFocusStatusTest {
    @Test fun maps_results() {
        assertEquals("Granted", AudioFocusStatus.describe(AudioManager.AUDIOFOCUS_REQUEST_GRANTED))
        assertTrue(AudioFocusStatus.describe(AudioManager.AUDIOFOCUS_REQUEST_FAILED).startsWith("Denied"))
        assertTrue(AudioFocusStatus.describe(AudioManager.AUDIOFOCUS_REQUEST_DELAYED).startsWith("Delayed"))
    }
}
