package com.outstanding.essencesuperalarm.data.model

import java.util.UUID

data class Alarm(
    val id: String = UUID.randomUUID().toString(),
    val hour: Int = 7,             // 0-23
    val minute: Int = 30,          // 0-59
    val isEnabled: Boolean = true,
    val repeatDays: Set<Int> = setOf(2, 3, 4, 5, 6), // 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri, 7=Sat
    val label: String = "Wake Up",
    val ringtoneUri: String = "default",
    val ringtoneName: String = "Nothing Ringtone 01",
    val isVibrate: Boolean = true,
    val missionConfig: MissionConfig = MissionConfig(),
    val snoozeMinutes: Int = 10,
    val skipOnce: Boolean = false,
    val skippedTriggerTimeMs: Long = 0L
) {
    fun hasActiveSkip(nowMs: Long = System.currentTimeMillis()): Boolean {
        return isEnabled && skipOnce && (skippedTriggerTimeMs <= 0L || skippedTriggerTimeMs + 60_000L > nowMs)
    }
    fun getFormattedTime(): String {
        val h = if (hour % 12 == 0) 12 else hour % 12
        return String.format("%02d:%02d", h, minute)
    }

    fun getAmPm(): String {
        return if (hour >= 12) "PM" else "AM"
    }

    fun getRepeatDaysSummary(): String {
        if (repeatDays.isEmpty()) return "Once"
        if (repeatDays.size == 7) return "Everyday"
        if (repeatDays == setOf(2, 3, 4, 5, 6)) return "Mon, Tue, Wed, Thu, Fri"
        if (repeatDays == setOf(1, 7)) return "Sat, Sun"

        val dayMap = mapOf(
            1 to "Sun", 2 to "Mon", 3 to "Tue", 4 to "Wed",
            5 to "Thu", 6 to "Fri", 7 to "Sat"
        )
        return repeatDays.sorted().mapNotNull { dayMap[it] }.joinToString(", ")
    }
}
