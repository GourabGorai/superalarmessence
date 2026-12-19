package com.outstanding.essencesuperalarm.alarm

object SnoozeHelper {
    const val MIN_SNOOZE_MINUTES = 1
    const val MAX_SNOOZE_MINUTES = 30
    const val DEFAULT_SNOOZE_MINUTES = 10
    const val MAX_SNOOZE_COUNT = 2
    val PRESET_MINUTES: List<Int> = listOf(5, 10, 15, 20, 25, 30)

    fun clampSnoozeMinutes(minutes: Int): Int =
        minutes.coerceIn(MIN_SNOOZE_MINUTES, MAX_SNOOZE_MINUTES)

    fun remainingSnoozes(usedCount: Int): Int =
        (MAX_SNOOZE_COUNT - usedCount.coerceAtLeast(0)).coerceAtLeast(0)

    fun canSnooze(usedCount: Int): Boolean =
        remainingSnoozes(usedCount) > 0

    fun nextSnoozeCount(usedCount: Int): Int =
        (usedCount.coerceAtLeast(0) + 1).coerceAtMost(MAX_SNOOZE_COUNT)

    fun formatRemainingLabel(usedCount: Int): String {
        val remaining = remainingSnoozes(usedCount)
        return if (remaining > 0) {
            "$remaining/$MAX_SNOOZE_COUNT left"
        } else {
            "Limit reached ($MAX_SNOOZE_COUNT/$MAX_SNOOZE_COUNT)"
        }
    }
}
