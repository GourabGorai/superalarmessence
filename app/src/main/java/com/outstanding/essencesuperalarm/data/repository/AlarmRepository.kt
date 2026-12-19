package com.outstanding.essencesuperalarm.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.model.MissionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AlarmRepository private constructor(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _alarms = MutableStateFlow<List<Alarm>>(emptyList())
    val alarms: StateFlow<List<Alarm>> = _alarms.asStateFlow()

    init {
        loadAlarms()
    }

    private fun loadAlarms() {
        val json = prefs.getString(KEY_ALARMS, null)
        if (json.isNullOrEmpty()) {
            val defaultAlarms = listOf(
                Alarm(
                    hour = 6,
                    minute = 30,
                    isEnabled = true,
                    repeatDays = setOf(2, 3, 4, 5, 6),
                    label = "Wake Up",
                    missionConfig = MissionConfig(
                        type = MissionType.MATH,
                        difficulty = "Medium",
                        targetCount = 3
                    )
                ),
                Alarm(
                    hour = 8,
                    minute = 0,
                    isEnabled = false,
                    repeatDays = setOf(1, 7),
                    label = "Weekend Chill",
                    missionConfig = MissionConfig(
                        type = MissionType.SHAKE,
                        targetCount = 20
                    )
                ),
                Alarm(
                    hour = 21,
                    minute = 30,
                    isEnabled = false,
                    repeatDays = setOf(1, 2, 3, 4, 5, 6, 7),
                    label = "Bedtime Reminder",
                    missionConfig = MissionConfig(
                        type = MissionType.NONE
                    )
                )
            )
            saveAlarmsToPrefs(defaultAlarms)
            _alarms.value = defaultAlarms
        } else {
            val type = object : TypeToken<List<Alarm>>() {}.type
            try {
                val list: List<Alarm> = gson.fromJson(json, type)
                val now = System.currentTimeMillis()
                var changed = false
                val cleaned = list.map { alarm ->
                    if (alarm.skipOnce && alarm.skippedTriggerTimeMs > 0L && alarm.skippedTriggerTimeMs + 60_000L <= now) {
                        changed = true
                        alarm.copy(skipOnce = false, skippedTriggerTimeMs = 0L)
                    } else {
                        alarm
                    }
                }
                _alarms.value = cleaned
                if (changed) {
                    saveAlarmsToPrefs(cleaned)
                }
            } catch (e: Exception) {
                _alarms.value = emptyList()
            }
        }
    }

    private fun saveAlarmsToPrefs(list: List<Alarm>) {
        val json = gson.toJson(list)
        prefs.edit().putString(KEY_ALARMS, json).apply()
    }

    fun addOrUpdateAlarm(alarm: Alarm) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == alarm.id }
        if (index >= 0) {
            current[index] = alarm
        } else {
            current.add(0, alarm)
        }
        _alarms.value = current
        saveAlarmsToPrefs(current)
    }

    fun toggleAlarm(id: String, isEnabled: Boolean) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val existing = current[index]
            val updated = if (isEnabled) {
                existing.copy(isEnabled = true)
            } else {
                existing.copy(isEnabled = false, skipOnce = false, skippedTriggerTimeMs = 0L)
            }
            current[index] = updated
            _alarms.value = current
            saveAlarmsToPrefs(current)
        }
    }

    fun setSkipOnce(id: String, skippedTriggerTimeMs: Long) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val updated = current[index].copy(
                skipOnce = true,
                skippedTriggerTimeMs = skippedTriggerTimeMs
            )
            current[index] = updated
            _alarms.value = current
            saveAlarmsToPrefs(current)
        }
    }

    fun clearSkipOnce(id: String) {
        val current = _alarms.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0 && (current[index].skipOnce || current[index].skippedTriggerTimeMs != 0L)) {
            val updated = current[index].copy(
                skipOnce = false,
                skippedTriggerTimeMs = 0L
            )
            current[index] = updated
            _alarms.value = current
            saveAlarmsToPrefs(current)
        }
    }

    fun clearExpiredSkipOnce(nowMs: Long = System.currentTimeMillis()) {
        val current = _alarms.value
        var changed = false
        val updated = current.map { alarm ->
            if (alarm.skipOnce && alarm.skippedTriggerTimeMs > 0L && alarm.skippedTriggerTimeMs + 60_000L <= nowMs) {
                changed = true
                alarm.copy(skipOnce = false, skippedTriggerTimeMs = 0L)
            } else {
                alarm
            }
        }
        if (changed) {
            _alarms.value = updated
            saveAlarmsToPrefs(updated)
        }
    }

    fun deleteAlarm(id: String) {
        val current = _alarms.value.filterNot { it.id == id }
        _alarms.value = current
        saveAlarmsToPrefs(current)
    }

    fun getAlarmById(id: String): Alarm? {
        return _alarms.value.find { it.id == id }
    }

    companion object {
        private const val PREF_NAME = "essence_alarm_prefs"
        private const val KEY_ALARMS = "key_alarms_list"

        @Volatile
        private var INSTANCE: AlarmRepository? = null

        fun getInstance(context: Context): AlarmRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = AlarmRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }
}
