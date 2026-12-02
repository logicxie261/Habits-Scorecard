package com.example

import com.example.data.model.HabitType
import com.example.notifications.HabitReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun habitType_cyclingAndScoreDeltas_areCorrect() {
        assertEquals(1, HabitType.POSITIVE.scoreDelta)
        assertEquals(0, HabitType.NEUTRAL.scoreDelta)
        assertEquals(-1, HabitType.NEGATIVE.scoreDelta)

        assertEquals(HabitType.NEUTRAL, HabitType.POSITIVE.next())
        assertEquals(HabitType.NEGATIVE, HabitType.NEUTRAL.next())
        assertEquals(HabitType.POSITIVE, HabitType.NEGATIVE.next())
    }

    @Test
    fun reminderScheduler_computesSameDayOrNextDayTriggerMillis() {
        val baseCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 2, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nowMillis = baseCal.timeInMillis

        val laterToday = HabitReminderScheduler.computeNextTriggerMillis(
            timeHHmm = "14:30",
            forceTomorrow = false,
            nowMillis = nowMillis
        )
        assertNotNull(laterToday)
        assertTrue(laterToday!! > nowMillis)
        val laterCal = Calendar.getInstance().apply { timeInMillis = laterToday }
        assertEquals(2, laterCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(14, laterCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, laterCal.get(Calendar.MINUTE))

        val earlierToday = HabitReminderScheduler.computeNextTriggerMillis(
            timeHHmm = "08:15",
            forceTomorrow = false,
            nowMillis = nowMillis
        )
        assertNotNull(earlierToday)
        val tomorrowCal = Calendar.getInstance().apply { timeInMillis = earlierToday!! }
        assertEquals(3, tomorrowCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, tomorrowCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(15, tomorrowCal.get(Calendar.MINUTE))
    }
}
