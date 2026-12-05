package com.drivemate.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.drivemate.greeting.GreetingDefaults
import com.drivemate.greeting.GreetingSlot
import com.drivemate.greeting.GreetingType
import com.drivemate.startup.StartupPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.driveMateStore

    val settings: Flow<AppSettings> = store.data.map { it.toSettings() }

    /** Atomic read-modify-write. */
    suspend fun update(block: (AppSettings) -> AppSettings) {
        store.edit { p -> p.write(block(p.toSettings())) }
    }

    suspend fun updateSlot(type: GreetingType, block: (GreetingSlot) -> GreetingSlot) = update { s ->
        s.copy(slots = s.slots.map { if (it.type == type) block(it) else it })
    }

    /**
     * Atomically decides whether to greet and, if so, records the claim in the same DataStore transaction.
     * This is what makes duplicate prevention survive process death and concurrent receivers.
     */
    suspend fun claimGreeting(
        nowElapsed: Long, bootId: Long, decider: (StartupPolicy.LastGreeting?) -> StartupPolicy.Decision
    ): StartupPolicy.Decision {
        var result: StartupPolicy.Decision? = null
        store.edit { p ->
            val el = p[K.LAST_G_ELAPSED]
            val bt = p[K.LAST_G_BOOT]
            val last = if (el != null && bt != null) StartupPolicy.LastGreeting(el, bt) else null
            val d = decider(last)
            if (d.play) {
                p[K.LAST_G_ELAPSED] = nowElapsed
                p[K.LAST_G_BOOT] = bootId
            }
            result = d
        }
        return checkNotNull(result)
    }

    /** Called when playback failed completely so that the next trigger may retry. */
    suspend fun clearLastGreeting() {
        store.edit { it.remove(K.LAST_G_ELAPSED); it.remove(K.LAST_G_BOOT) }
    }
}

private fun Preferences.toSettings(): AppSettings {
    val d = AppSettings()
    return AppSettings(
        onboardingDone = this[K.ONBOARDING] ?: d.onboardingDone,
        personName = this[K.NAME] ?: d.personName,
        vehicleName = this[K.VEHICLE] ?: d.vehicleName,
        languageTag = this[K.LANG] ?: d.languageTag,
        preferFemale = this[K.FEMALE] ?: d.preferFemale,
        voiceName = this[K.VOICE] ?: d.voiceName,
        speechRate = this[K.RATE] ?: d.speechRate,
        pitch = this[K.PITCH] ?: d.pitch,
        autoGreeting = this[K.AUTO] ?: d.autoGreeting,
        greetOnBoot = this[K.ON_BOOT] ?: d.greetOnBoot,
        greetOnWake = this[K.ON_WAKE] ?: d.greetOnWake,
        openDashboardOnBoot = this[K.OPEN_DASH] ?: d.openDashboardOnBoot,
        wakeCooldownMinutes = this[K.COOLDOWN] ?: d.wakeCooldownMinutes,
        slots = GreetingType.values().map { t ->
            val def = GreetingDefaults.slot(t)
            GreetingSlot(
                t,
                this[K.slotOn(t)] ?: def.enabled,
                this[K.slotStart(t)] ?: def.startMinute,
                this[K.slotEnd(t)] ?: def.endMinute,
                this[K.slotMsg(t)] ?: def.message
            )
        }
    )
}

private fun androidx.datastore.preferences.core.MutablePreferences.write(s: AppSettings) {
    this[K.ONBOARDING] = s.onboardingDone
    this[K.NAME] = s.personName
    this[K.VEHICLE] = s.vehicleName
    this[K.LANG] = s.languageTag
    this[K.FEMALE] = s.preferFemale
    this[K.VOICE] = s.voiceName
    this[K.RATE] = s.speechRate
    this[K.PITCH] = s.pitch
    this[K.AUTO] = s.autoGreeting
    this[K.ON_BOOT] = s.greetOnBoot
    this[K.ON_WAKE] = s.greetOnWake
    this[K.OPEN_DASH] = s.openDashboardOnBoot
    this[K.COOLDOWN] = s.wakeCooldownMinutes
    s.slots.forEach { sl ->
        this[K.slotOn(sl.type)] = sl.enabled
        this[K.slotStart(sl.type)] = sl.startMinute
        this[K.slotEnd(sl.type)] = sl.endMinute
        this[K.slotMsg(sl.type)] = sl.message
    }
}
