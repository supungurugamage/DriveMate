package com.drivemate.startup

enum class StartupSource { BOOT_COMPLETED, SCREEN_ON, USER_PRESENT, APP_RESUME }

enum class StartupEventType { COLD_BOOT, WAKE_FROM_SLEEP, NORMAL_APP_RESUME }

/**
 * Pure decision logic: classifies an event and decides whether to greet.
 * Clock-independent: uses elapsedRealtime (monotonic, counts sleep, resets on reboot) and Android's boot_count,
 * because head-unit wall clocks are often wrong until GPS/NTP sync.
 */
object StartupPolicy {
    data class LastGreeting(val elapsedMs: Long, val bootId: Long)

    data class Input(
        val source: StartupSource,
        val onboardingDone: Boolean,
        val autoGreeting: Boolean,
        val greetOnBoot: Boolean,
        val greetOnWake: Boolean,
        val cooldownMs: Long,
        val nowElapsedMs: Long,
        val bootId: Long,          // Settings.Global.BOOT_COUNT, or -1 if unavailable
        val last: LastGreeting?
    )

    data class Decision(val type: StartupEventType, val play: Boolean, val reason: String)

    fun sameBoot(i: Input): Boolean {
        val l = i.last ?: return false
        return if (i.bootId >= 0 && l.bootId >= 0) i.bootId == l.bootId
        else i.nowElapsedMs >= l.elapsedMs // elapsedRealtime restarts from 0 after a reboot
    }

    fun classify(i: Input): StartupEventType = when {
        i.source == StartupSource.BOOT_COMPLETED -> StartupEventType.COLD_BOOT
        !sameBoot(i) -> StartupEventType.COLD_BOOT // nothing greeted yet this boot (receiver missed / first run)
        i.source == StartupSource.APP_RESUME -> StartupEventType.NORMAL_APP_RESUME
        else -> StartupEventType.WAKE_FROM_SLEEP
    }

    fun decide(i: Input): Decision {
        val type = classify(i)
        if (!i.onboardingDone) return Decision(type, false, "Setup not completed")
        if (!i.autoGreeting) return Decision(type, false, "Automatic greeting is OFF")
        return when (type) {
            StartupEventType.COLD_BOOT -> when {
                !i.greetOnBoot -> Decision(type, false, "Greeting on boot is OFF")
                sameBoot(i) -> Decision(type, false, "Duplicate blocked: already greeted during this boot")
                else -> Decision(type, true, "Cold boot greeting")
            }
            StartupEventType.WAKE_FROM_SLEEP -> {
                val sinceLast = i.nowElapsedMs - (i.last?.elapsedMs ?: 0L)
                when {
                    !i.greetOnWake -> Decision(type, false, "Greeting on wake is OFF")
                    sinceLast < i.cooldownMs -> Decision(type, false, "Duplicate blocked: last greeting ${sinceLast / 1000}s ago (cooldown ${i.cooldownMs / 1000}s)")
                    else -> Decision(type, true, "Wake greeting")
                }
            }
            StartupEventType.NORMAL_APP_RESUME -> Decision(type, false, "Normal app resume - no greeting")
        }
    }
}
