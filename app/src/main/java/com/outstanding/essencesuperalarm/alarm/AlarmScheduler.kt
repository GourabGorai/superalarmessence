package com.outstanding.essencesuperalarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.outstanding.essencesuperalarm.MainActivity
import com.outstanding.essencesuperalarm.data.model.Alarm
import java.util.Calendar

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(alarm: Alarm) {
        if (!alarm.isEnabled) {
            cancel(alarm.id)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // Should request permission if needed
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
            }
        }

        val triggerTimeMs = calculateTriggerTimeForAlarm(alarm)

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarm.id)
            putExtra(EXTRA_ALARM_LABEL, alarm.label)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val showPendingIntent = PendingIntent.getActivity(
            context,
            alarm.id.hashCode() + 1,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTimeMs, showPendingIntent)
                alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun scheduleReAlarm(
        alarmId: String,
        delaySeconds: Int = 30,
        alarmLabel: String = "Alarm",
        isMissionTimeout: Boolean = false,
        snoozeCount: Int = 0
    ) {
        val triggerTimeMs = System.currentTimeMillis() + (delaySeconds * 1000L)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_ALARM_LABEL, alarmLabel)
            putExtra(EXTRA_IS_RE_ALARM, true)
            putExtra(EXTRA_MISSION_TIMEOUT, isMissionTimeout)
            putExtra(EXTRA_SNOOZE_COUNT, snoozeCount.coerceAtLeast(0))
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (alarmId + "_realarm").hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelReAlarm(alarmId: String) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (alarmId + "_realarm").hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancel(alarmId: String) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        cancelReAlarm(alarmId)
    }

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_ALARM_LABEL = "extra_alarm_label"
        const val EXTRA_IS_RE_ALARM = "extra_is_re_alarm"
        const val EXTRA_MISSION_TIMEOUT = "extra_mission_timeout"
        const val EXTRA_RESUME_MISSION = "extra_resume_mission"
        const val EXTRA_SNOOZE_COUNT = "extra_snooze_count"

        fun calculateNextTriggerTime(
            hour: Int,
            minute: Int,
            repeatDays: Set<Int>,
            fromTimeMs: Long = System.currentTimeMillis()
        ): Long {
            val now = Calendar.getInstance().apply { timeInMillis = fromTimeMs }
            val target = Calendar.getInstance().apply {
                timeInMillis = fromTimeMs
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (repeatDays.isEmpty()) {
                if (!target.after(now)) {
                    target.add(Calendar.DAY_OF_YEAR, 1)
                }
                return target.timeInMillis
            }

            // Repeat days logic
            var daysToAdd = 0
            while (true) {
                val checkCal = Calendar.getInstance().apply {
                    timeInMillis = target.timeInMillis
                    add(Calendar.DAY_OF_YEAR, daysToAdd)
                }
                val currentDayOfWeek = checkCal.get(Calendar.DAY_OF_WEEK)
                if (repeatDays.contains(currentDayOfWeek)) {
                    if (daysToAdd == 0 && checkCal.after(now)) {
                        return checkCal.timeInMillis
                    } else if (daysToAdd > 0) {
                        return checkCal.timeInMillis
                    }
                }
                daysToAdd++
                if (daysToAdd > 14) break
            }

            if (!target.after(now)) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            return target.timeInMillis
        }

        fun calculateTriggerTimeForAlarm(
            alarm: Alarm,
            nowMs: Long = System.currentTimeMillis()
        ): Long {
            val nextNormalMs = calculateNextTriggerTime(alarm.hour, alarm.minute, alarm.repeatDays, nowMs)
            if (!alarm.skipOnce) {
                return nextNormalMs
            }

            val skipTargetMs = if (alarm.skippedTriggerTimeMs > 0L) {
                alarm.skippedTriggerTimeMs
            } else {
                nextNormalMs
            }

            // If the skipped ring time has already passed, resume normal scheduling
            if (skipTargetMs + 60_000L <= nowMs) {
                return nextNormalMs
            }

            return if (alarm.repeatDays.isNotEmpty()) {
                calculateNextTriggerTime(alarm.hour, alarm.minute, alarm.repeatDays, skipTargetMs + 60_000L)
            } else {
                // One-time alarm: skip this ring and schedule the same time on the following day
                Calendar.getInstance().apply {
                    timeInMillis = skipTargetMs
                    add(Calendar.DAY_OF_YEAR, 1)
                }.timeInMillis
            }
        }

        fun formatShortDayLabel(
            timestampMs: Long,
            nowMs: Long = System.currentTimeMillis()
        ): String {
            val nowCal = Calendar.getInstance().apply { timeInMillis = nowMs }
            val targetCal = Calendar.getInstance().apply { timeInMillis = timestampMs }
            val tomorrowCal = Calendar.getInstance().apply {
                timeInMillis = nowMs
                add(Calendar.DAY_OF_YEAR, 1)
            }

            val sameYearAndDay: (Calendar, Calendar) -> Boolean = { a, b ->
                a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                    a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
            }

            return when {
                sameYearAndDay(targetCal, nowCal) -> "Today"
                sameYearAndDay(targetCal, tomorrowCal) -> "Tomorrow"
                else -> when (targetCal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.SUNDAY -> "Sun"
                    Calendar.MONDAY -> "Mon"
                    Calendar.TUESDAY -> "Tue"
                    Calendar.WEDNESDAY -> "Wed"
                    Calendar.THURSDAY -> "Thu"
                    Calendar.FRIDAY -> "Fri"
                    Calendar.SATURDAY -> "Sat"
                    else -> ""
                }
            }
        }
    }
}
