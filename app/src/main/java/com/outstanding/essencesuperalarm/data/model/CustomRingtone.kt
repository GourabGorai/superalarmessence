package com.outstanding.essencesuperalarm.data.model

import java.util.UUID

data class CustomRingtone(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val uriOrPath: String,
    val isBuiltIn: Boolean = false
)

object BuiltInRingtones {
    val list = listOf(
        CustomRingtone(id = "default", name = "Default Alarm Sound", uriOrPath = "default", isBuiltIn = true),
        CustomRingtone(id = "nothing_01", name = "Nothing Ringtone 01", uriOrPath = "nothing_01", isBuiltIn = true),
        CustomRingtone(id = "nothing_02", name = "Nothing Ringtone 02", uriOrPath = "nothing_02", isBuiltIn = true),
        CustomRingtone(id = "gentle_chimes", name = "Gentle Chimes", uriOrPath = "gentle_chimes", isBuiltIn = true),
        CustomRingtone(id = "energetic_pulse", name = "Energetic Pulse", uriOrPath = "energetic_pulse", isBuiltIn = true),
        CustomRingtone(id = "siren_alarm", name = "Siren Alarm", uriOrPath = "siren_alarm", isBuiltIn = true)
    )
}
