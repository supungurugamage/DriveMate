package com.drivemate

import com.drivemate.startup.StartupEventType.*
import com.drivemate.startup.StartupPolicy
import com.drivemate.startup.StartupPolicy.LastGreeting
import com.drivemate.startup.StartupSource
import com.drivemate.startup.StartupSource.*
import org.junit.Assert.*
import org.junit.Test

class StartupPolicyTest {
    private fun input(
        source: StartupSource, last: LastGreeting? = null, now: Long = 60_000, bootId: Long = 10,
        done: Boolean = true, auto: Boolean = true, onBoot: Boolean = true, onWake: Boolean = true, cooldown: Long = 180_000
    ) = StartupPolicy.Input(source, done, auto, onBoot, onWake, cooldown, now, bootId, last)

    @Test fun first_installation_resume_greets_once_after_setup() {
        val d = StartupPolicy.decide(input(APP_RESUME, last = null))
        assertEquals(COLD_BOOT, d.type); assertTrue(d.play)
    }
    @Test fun nothing_plays_before_onboarding() = assertFalse(StartupPolicy.decide(input(BOOT_COMPLETED, done = false)).play)
    @Test fun full_reboot_plays() {
        val d = StartupPolicy.decide(input(BOOT_COMPLETED, last = LastGreeting(900_000, 9), bootId = 10, now = 20_000))
        assertEquals(COLD_BOOT, d.type); assertTrue(d.play)
    }
    @Test fun duplicate_boot_blocked_after_claim() {
        val last = LastGreeting(25_000, 10)
        assertFalse(StartupPolicy.decide(input(BOOT_COMPLETED, last, now = 30_000)).play)  // duplicate broadcast
        assertFalse(StartupPolicy.decide(input(APP_RESUME, last, now = 31_000)).play)       // app opens right after
    }
    @Test fun sleep_wake_plays_after_cooldown() {
        val d = StartupPolicy.decide(input(SCREEN_ON, LastGreeting(0, 10), now = 10 * 60_000))
        assertEquals(WAKE_FROM_SLEEP, d.type); assertTrue(d.play)
    }
    @Test fun screen_on_and_user_present_pair_only_greets_once() {
        val first = StartupPolicy.decide(input(SCREEN_ON, LastGreeting(0, 10), now = 600_000))
        assertTrue(first.play)
        val second = StartupPolicy.decide(input(USER_PRESENT, LastGreeting(600_000, 10), now = 602_000))
        assertFalse(second.play); assertTrue(second.reason.startsWith("Duplicate"))
    }
    @Test fun normal_resume_never_greets() {
        val d = StartupPolicy.decide(input(APP_RESUME, LastGreeting(0, 10), now = 99_999_999))
        assertEquals(NORMAL_APP_RESUME, d.type); assertFalse(d.play)
    }
    @Test fun extended_inactivity_30_days_new_boot_greets() {
        val d = StartupPolicy.decide(input(BOOT_COMPLETED, LastGreeting(2_000_000_000, 40), bootId = 41, now = 15_000))
        assertTrue(d.play)
    }
    @Test fun extended_inactivity_without_boot_count_uses_elapsed_reset() {
        // boot_count unavailable (-1): elapsedRealtime went backwards => device rebooted
        val d = StartupPolicy.decide(input(SCREEN_ON, LastGreeting(2_000_000_000, -1), bootId = -1, now = 40_000))
        assertEquals(COLD_BOOT, d.type); assertTrue(d.play)
    }
    @Test fun long_sleep_same_boot_wake_greets() {
        val d = StartupPolicy.decide(input(SCREEN_ON, LastGreeting(1_000, 10), now = 30L * 24 * 3600 * 1000))
        assertEquals(WAKE_FROM_SLEEP, d.type); assertTrue(d.play)
    }
    @Test fun switches_are_respected() {
        assertFalse(StartupPolicy.decide(input(BOOT_COMPLETED, auto = false)).play)
        assertFalse(StartupPolicy.decide(input(BOOT_COMPLETED, onBoot = false)).play)
        assertFalse(StartupPolicy.decide(input(SCREEN_ON, LastGreeting(0, 10), now = 999_999, onWake = false)).play)
    }
}
