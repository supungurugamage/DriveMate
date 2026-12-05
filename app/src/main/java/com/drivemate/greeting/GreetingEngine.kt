package com.drivemate.greeting

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Greeting(val slot: GreetingSlot, val text: String)

object GreetingEngine {

    fun contains(slot: GreetingSlot, minuteOfDay: Int): Boolean =
        if (slot.startMinute <= slot.endMinute) minuteOfDay in slot.startMinute..slot.endMinute
        else minuteOfDay >= slot.startMinute || minuteOfDay <= slot.endMinute // wraps midnight

    /**
     * Picks the slot for [minuteOfDay].
     * 1. The first slot (Morning, Afternoon, Evening order) whose range contains the minute.
     * 2. MIDNIGHT RULE: if no range covers the minute (default 00:00-04:59), use Morning.
     * Returns null when the chosen slot is disabled (user chose not to greet at that time).
     */
    fun select(slots: List<GreetingSlot>, minuteOfDay: Int, ignoreEnabled: Boolean = false): GreetingSlot? {
        val ordered = GreetingType.values().mapNotNull { t -> slots.firstOrNull { it.type == t } }
        val chosen = ordered.firstOrNull { contains(it, minuteOfDay) }
            ?: ordered.firstOrNull { it.type == GreetingType.MORNING }
            ?: return null
        return if (chosen.enabled || ignoreEnabled) chosen else null
    }

    fun render(template: String, name: String, vehicle: String, now: LocalDateTime, locale: Locale = Locale.getDefault()): String {
        val time = now.format(DateTimeFormatter.ofPattern("h:mm a", locale))
        val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale))
        return template
            .replace("{name}", name)
            .replace("{vehicle}", vehicle)
            .replace("{time}", time)
            .replace("{date}", date)
    }

    fun build(
        slots: List<GreetingSlot>, name: String, vehicle: String, now: LocalDateTime,
        ignoreEnabled: Boolean = false, locale: Locale = Locale.getDefault()
    ): Greeting? {
        val slot = select(slots, now.hour * 60 + now.minute, ignoreEnabled) ?: return null
        return Greeting(slot, render(slot.message, name, vehicle, now, locale))
    }

    /** "HH:mm" (24h) -> minute of day, or null if invalid. */
    fun parseTime(text: String): Int? {
        val m = Regex("""^\s*(\d{1,2}):(\d{2})\s*$""").matchEntire(text) ?: return null
        val h = m.groupValues[1].toInt()
        val min = m.groupValues[2].toInt()
        return if (h in 0..23 && min in 0..59) h * 60 + min else null
    }

    fun formatTime(minuteOfDay: Int): String = "%02d:%02d".format(minuteOfDay / 60, minuteOfDay % 60)
}
