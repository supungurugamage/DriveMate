package com.drivemate.tts

import android.media.AudioManager

object AudioFocusStatus {
    fun describe(result: Int): String = when (result) {
        AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> "Granted"
        AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> "Delayed (speaking anyway)"
        AudioManager.AUDIOFOCUS_REQUEST_FAILED -> "Denied (speaking anyway)"
        else -> "Unknown ($result)"
    }
}
