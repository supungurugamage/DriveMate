package com.drivemate.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.drivemate.startup.StartupPolicy
import com.drivemate.startup.StartupSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DiagnosticsRepository(context: Context) {
    private val store = context.applicationContext.driveMateStore

    val state: Flow<DiagState> = store.data.map { p ->
        val d = DiagState()
        DiagState(
            lastBootWall = p[K.D_BOOT] ?: 0,
            lastWakeWall = p[K.D_WAKE] ?: 0,
            lastGreetingWall = p[K.D_GREET] ?: 0,
            ttsStatus = p[K.D_TTS] ?: d.ttsStatus,
            audioStatus = p[K.D_AUDIO] ?: d.audioStatus,
            lastEvent = p[K.D_EVENT] ?: d.lastEvent,
            duplicateStatus = p[K.D_DUP] ?: d.duplicateStatus
        )
    }

    suspend fun markBoot() = store.edit { it[K.D_BOOT] = System.currentTimeMillis() }
    suspend fun markWake() = store.edit { it[K.D_WAKE] = System.currentTimeMillis() }
    suspend fun markGreetingPlayed() = store.edit { it[K.D_GREET] = System.currentTimeMillis() }
    suspend fun setTts(status: String) = store.edit { it[K.D_TTS] = status }
    suspend fun setAudio(status: String) = store.edit { it[K.D_AUDIO] = status }

    suspend fun recordEvent(source: StartupSource, d: StartupPolicy.Decision) = store.edit {
        it[K.D_EVENT] = "${d.type.name} (via ${source.name}) at ${java.time.LocalDateTime.now().withNano(0)}"
        it[K.D_DUP] = if (d.play) "Allowed: ${d.reason}" else "Skipped: ${d.reason}"
    }
}
