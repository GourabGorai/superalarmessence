package com.outstanding.essencesuperalarm

import com.outstanding.essencesuperalarm.data.model.AlarmGreetingHelper
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmGreetingHelperTest {

    @Test
    fun morningHoursReturnGoodMorning() {
        for (h in 4..11) {
            assertEquals("Good Morning", AlarmGreetingHelper.getGreetingForHour(h).title)
        }
    }

    @Test
    fun afternoonHoursReturnGoodAfternoon() {
        for (h in 12..16) {
            assertEquals("Good Afternoon", AlarmGreetingHelper.getGreetingForHour(h).title)
        }
    }

    @Test
    fun eveningHoursReturnGoodEvening() {
        for (h in 17..20) {
            assertEquals("Good Evening", AlarmGreetingHelper.getGreetingForHour(h).title)
        }
    }

    @Test
    fun nightHoursReturnGoodNight() {
        for (h in listOf(21, 22, 23, 0, 1, 2, 3)) {
            assertEquals("Good Night", AlarmGreetingHelper.getGreetingForHour(h).title)
        }
    }
}
