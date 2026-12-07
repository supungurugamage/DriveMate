package com.drivemate.greeting

/** Exactly three greeting types. There is intentionally no night/late-night type. */
enum class GreetingType(val title: String) {
    MORNING("Good Morning"),
    AFTERNOON("Good Afternoon"),
    EVENING("Good Evening")
}

/** Time range in minutes since midnight, both ends inclusive. start > end means the range wraps midnight. */
data class GreetingSlot(
    val type: GreetingType,
    val enabled: Boolean,
    val startMinute: Int,
    val endMinute: Int,
    val message: String
)

object GreetingDefaults {
    const val MORNING_MSG = "Hi {name}! Good morning. Your {vehicle} is ready for the ride. Have a wonderful day and drive safely!"
    const val AFTERNOON_MSG = "Hello {name}! Good afternoon. Your {vehicle} is ready. Hope you are having a great day!"
    const val EVENING_MSG = "Hi {name}! Good evening. Your {vehicle} is ready for another journey. Drive safely!"

    fun slot(type: GreetingType): GreetingSlot = when (type) {
        GreetingType.MORNING -> GreetingSlot(type, true, 5 * 60, 11 * 60 + 59, MORNING_MSG)
        GreetingType.AFTERNOON -> GreetingSlot(type, true, 12 * 60, 16 * 60 + 59, AFTERNOON_MSG)
        GreetingType.EVENING -> GreetingSlot(type, true, 17 * 60, 23 * 60 + 59, EVENING_MSG)
    }

    fun slots(): List<GreetingSlot> = GreetingType.values().map { slot(it) }
}
