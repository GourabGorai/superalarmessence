package com.outstanding.essencesuperalarm.data.model

data class AlarmGreeting(
    val title: String,
    val subtitle: String,
    val emoji: String
)

object AlarmGreetingHelper {
    fun getGreetingForHour(hour24: Int): AlarmGreeting {
        val normalizedHour = ((hour24 % 24) + 24) % 24
        return when (normalizedHour) {
            in 4..11 -> AlarmGreeting(
                title = "Good Morning",
                subtitle = "Alarm mission completed. Rise and shine!",
                emoji = "☀️"
            )
            in 12..16 -> AlarmGreeting(
                title = "Good Afternoon",
                subtitle = "Alarm mission completed. Have a productive afternoon!",
                emoji = "🌤️"
            )
            in 17..20 -> AlarmGreeting(
                title = "Good Evening",
                subtitle = "Alarm mission completed. Enjoy your evening!",
                emoji = "🌆"
            )
            else -> AlarmGreeting(
                title = "Good Night",
                subtitle = "Alarm mission completed. Have a restful night!",
                emoji = "🌙"
            )
        }
    }
}
