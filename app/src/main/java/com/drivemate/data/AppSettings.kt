package com.drivemate.data

import com.drivemate.greeting.GreetingDefaults
import com.drivemate.greeting.GreetingSlot

data class AppSettings(
    val onboardingDone: Boolean = false,
    val personName: String = "Supun",
    val vehicleName: String = "Suzuki Alto 800 LXI",
    val languageTag: String = "en-US",          // "en-US" or "si-LK"
    val preferFemale: Boolean = true,
    val voiceName: String = "",                 // "" = automatic
    val speechRate: Float = 1.0f,
    val pitch: Float = 1.0f,
    val autoGreeting: Boolean = true,
    val greetOnBoot: Boolean = true,
    val greetOnWake: Boolean = true,
    val openDashboardOnBoot: Boolean = true,
    val wakeCooldownMinutes: Int = 3,
    val slots: List<GreetingSlot> = GreetingDefaults.slots()
)

/** Diagnostic values. Wall-clock fields are epoch millis, 0 = never. */
data class DiagState(
    val lastBootWall: Long = 0,
    val lastWakeWall: Long = 0,
    val lastGreetingWall: Long = 0,
    val ttsStatus: String = "Not initialised yet",
    val audioStatus: String = "No playback yet",
    val lastEvent: String = "None",
    val duplicateStatus: String = "No events yet"
)
