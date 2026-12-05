package com.drivemate

import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drivemate.data.SettingsRepository
import com.drivemate.data.driveMateStore
import com.drivemate.greeting.GreetingType
import com.drivemate.startup.StartupEventType
import com.drivemate.startup.StartupPolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Run on a device/emulator: ./gradlew connectedDebugAndroidTest */
@RunWith(AndroidJUnit4::class)
class SettingsPersistenceTest {
    private val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val repo = SettingsRepository(ctx)

    @Before fun clean() = runBlocking { ctx.driveMateStore.edit { it.clear() } }

    @Test fun first_installation_defaults() = runBlocking {
        val s = repo.settings.first()
        assertFalse(s.onboardingDone)
        assertEquals("Supun", s.personName)
        assertEquals("Suzuki Alto 800 LXI", s.vehicleName)
        assertEquals(3, s.slots.size)
    }

    @Test fun settings_and_custom_greetings_persist() = runBlocking {
        repo.update { it.copy(onboardingDone = true, personName = "Nimal", speechRate = 1.4f, pitch = 1.2f) }
        repo.updateSlot(GreetingType.EVENING) { it.copy(message = "Custom {name}", startMinute = 18 * 60) }
        val s = SettingsRepository(ctx).settings.first() // fresh instance == "after restart"
        assertTrue(s.onboardingDone); assertEquals("Nimal", s.personName)
        assertEquals(1.4f, s.speechRate, 0.001f)
        val ev = s.slots.first { it.type == GreetingType.EVENING }
        assertEquals("Custom {name}", ev.message); assertEquals(18 * 60, ev.startMinute)
    }

    @Test fun duplicate_claim_is_persistent_and_atomic() = runBlocking {
        fun decide(last: StartupPolicy.LastGreeting?) = StartupPolicy.decide(
            StartupPolicy.Input(com.drivemate.startup.StartupSource.BOOT_COMPLETED, true, true, true, true, 180_000, 5_000, 7, last))
        val a = repo.claimGreeting(5_000, 7, ::decide)
        val b = SettingsRepository(ctx).claimGreeting(6_000, 7, ::decide)
        assertTrue(a.play); assertFalse(b.play); assertEquals(StartupEventType.COLD_BOOT, b.type)
        repo.clearLastGreeting()
        assertTrue(repo.claimGreeting(7_000, 7, ::decide).play)
    }
}
