package com.drivemate

import com.drivemate.greeting.*
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDateTime
import java.util.Locale

class GreetingEngineTest {
    private val slots = GreetingDefaults.slots()
    private fun at(h: Int, m: Int) = LocalDateTime.of(2026, 12, 5, h, m)
    private fun typeAt(h: Int, m: Int) = GreetingEngine.build(slots, "Supun", "Alto", at(h, m), locale = Locale.US)!!.slot.type

    @Test fun morning_0500() = assertEquals(GreetingType.MORNING, typeAt(5, 0))
    @Test fun morning_1159() = assertEquals(GreetingType.MORNING, typeAt(11, 59))
    @Test fun afternoon_1200() = assertEquals(GreetingType.AFTERNOON, typeAt(12, 0))
    @Test fun afternoon_1659() = assertEquals(GreetingType.AFTERNOON, typeAt(16, 59))
    @Test fun evening_1700() = assertEquals(GreetingType.EVENING, typeAt(17, 0))
    @Test fun evening_2359_boundary() = assertEquals(GreetingType.EVENING, typeAt(23, 59))
    @Test fun midnight_0000_boundary_isMorning() = assertEquals(GreetingType.MORNING, typeAt(0, 0))
    @Test fun late_0459_boundary_isMorning() = assertEquals(GreetingType.MORNING, typeAt(4, 59))
    @Test fun every_minute_of_day_has_a_greeting_and_never_night() {
        for (min in 0 until 1440) assertNotNull(GreetingEngine.select(slots, min))
        assertEquals(setOf("MORNING", "AFTERNOON", "EVENING"), GreetingType.values().map { it.name }.toSet())
        slots.forEach { assertFalse(it.message.contains("night", ignoreCase = true)) }
        GreetingType.values().forEach { assertFalse(it.title.contains("night", ignoreCase = true)) }
    }
    @Test fun variables_are_replaced() {
        val g = GreetingEngine.build(slots, "Supun", "Suzuki Alto 800 LXI", at(8, 30), locale = Locale.US)!!
        assertTrue(g.text.startsWith("Hi Supun! Good morning. Your Suzuki Alto 800 LXI is ready"))
        assertFalse(g.text.contains("{"))
    }
    @Test fun time_and_date_variables() {
        val t = GreetingEngine.render("{time} / {date}", "x", "y", at(14, 5), Locale.US)
        assertEquals("2:05 PM / Saturday, 5 December 2026", t)
    }
    @Test fun custom_message_and_range() {
        val custom = slots.map { if (it.type == GreetingType.AFTERNOON) it.copy(startMinute = 13 * 60, message = "Yo {name}") else it }
        assertEquals(GreetingType.MORNING, GreetingEngine.select(custom, 12 * 60 + 30)?.type) // gap -> morning rule
        assertEquals("Yo Sam", GreetingEngine.build(custom, "Sam", "v", at(13, 0), locale = Locale.US)?.text)
    }
    @Test fun range_wrapping_midnight() {
        val wrap = GreetingDefaults.slot(GreetingType.EVENING).copy(startMinute = 22 * 60, endMinute = 2 * 60)
        assertTrue(GreetingEngine.contains(wrap, 23 * 60 + 59))
        assertTrue(GreetingEngine.contains(wrap, 0))
        assertTrue(GreetingEngine.contains(wrap, 2 * 60))
        assertFalse(GreetingEngine.contains(wrap, 3 * 60))
    }
    @Test fun disabled_slot_gives_no_greeting_but_preview_ignores_it() {
        val off = slots.map { if (it.type == GreetingType.EVENING) it.copy(enabled = false) else it }
        assertNull(GreetingEngine.build(off, "a", "b", at(20, 0)))
        assertNotNull(GreetingEngine.build(off, "a", "b", at(20, 0), ignoreEnabled = true))
    }
    @Test fun parse_and_format_time() {
        assertEquals(5 * 60, GreetingEngine.parseTime("05:00"))
        assertEquals(23 * 60 + 59, GreetingEngine.parseTime("23:59"))
        assertNull(GreetingEngine.parseTime("24:00"))
        assertNull(GreetingEngine.parseTime("5pm"))
        assertEquals("04:59", GreetingEngine.formatTime(299))
    }
}
