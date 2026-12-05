package com.drivemate.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.drivemate.greeting.GreetingType

/** Single DataStore instance for the whole app (settings + persistent event tracking). */
val Context.driveMateStore by preferencesDataStore(name = "drivemate")

internal object K {
    val ONBOARDING = booleanPreferencesKey("onboarding_done")
    val NAME = stringPreferencesKey("person_name")
    val VEHICLE = stringPreferencesKey("vehicle_name")
    val LANG = stringPreferencesKey("language_tag")
    val FEMALE = booleanPreferencesKey("prefer_female")
    val VOICE = stringPreferencesKey("voice_name")
    val RATE = floatPreferencesKey("speech_rate")
    val PITCH = floatPreferencesKey("pitch")
    val AUTO = booleanPreferencesKey("auto_greeting")
    val ON_BOOT = booleanPreferencesKey("greet_on_boot")
    val ON_WAKE = booleanPreferencesKey("greet_on_wake")
    val OPEN_DASH = booleanPreferencesKey("open_dashboard")
    val COOLDOWN = intPreferencesKey("wake_cooldown_min")

    fun slotOn(t: GreetingType) = booleanPreferencesKey("slot_${t.name}_on")
    fun slotStart(t: GreetingType) = intPreferencesKey("slot_${t.name}_start")
    fun slotEnd(t: GreetingType) = intPreferencesKey("slot_${t.name}_end")
    fun slotMsg(t: GreetingType) = stringPreferencesKey("slot_${t.name}_msg")

    // persistent duplicate-prevention state
    val LAST_G_ELAPSED = longPreferencesKey("last_greet_elapsed")
    val LAST_G_BOOT = longPreferencesKey("last_greet_boot")

    // diagnostics
    val D_BOOT = longPreferencesKey("diag_boot")
    val D_WAKE = longPreferencesKey("diag_wake")
    val D_GREET = longPreferencesKey("diag_greet")
    val D_TTS = stringPreferencesKey("diag_tts")
    val D_AUDIO = stringPreferencesKey("diag_audio")
    val D_EVENT = stringPreferencesKey("diag_event")
    val D_DUP = stringPreferencesKey("diag_dup")
}
