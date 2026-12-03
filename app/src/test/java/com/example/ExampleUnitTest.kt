package com.example

import com.example.data.local.HabitEntity
import com.example.data.model.HabitType
import com.example.data.model.RepeatFrequency
import com.example.notifications.HabitNotificationHelper
import com.example.notifications.HabitReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
            forceNextCycle = false,
            repeatFrequency = RepeatFrequency.DAILY,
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
            forceNextCycle = false,
            repeatFrequency = RepeatFrequency.DAILY,
            nowMillis = nowMillis
        )
        assertNotNull(earlierToday)
        val tomorrowCal = Calendar.getInstance().apply { timeInMillis = earlierToday!! }
        assertEquals(3, tomorrowCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, tomorrowCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(15, tomorrowCal.get(Calendar.MINUTE))
    }

    @Test
    fun reminderScheduler_supportsEvery2DaysAndWeekdays() {
        // 2026-12-04 is a Friday
        val fridayCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fridayMillis = fridayCal.timeInMillis

        // EVERY_2_DAYS with forceNextCycle jumps +2 days to Dec 6
        val twoDaysLater = HabitReminderScheduler.computeNextTriggerMillis(
            timeHHmm = "09:00",
            forceNextCycle = true,
            repeatFrequency = RepeatFrequency.EVERY_2_DAYS,
            nowMillis = fridayMillis
        )
        assertNotNull(twoDaysLater)
        val twoDaysCal = Calendar.getInstance().apply { timeInMillis = twoDaysLater!! }
        assertEquals(6, twoDaysCal.get(Calendar.DAY_OF_MONTH))

        // WEEKDAYS from Friday with forceNextCycle skips Sat/Sun and lands on Monday Dec 7
        val nextWeekday = HabitReminderScheduler.computeNextTriggerMillis(
            timeHHmm = "09:00",
            forceNextCycle = true,
            repeatFrequency = RepeatFrequency.WEEKDAYS,
            nowMillis = fridayMillis
        )
        assertNotNull(nextWeekday)
        val mondayCal = Calendar.getInstance().apply { timeInMillis = nextWeekday!! }
        assertEquals(Calendar.MONDAY, mondayCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(7, mondayCal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun notificationHelper_resolvesUniqueChannelIdsForCustomSounds() {
        assertEquals(
            HabitNotificationHelper.CHANNEL_SILENT_ID,
            HabitNotificationHelper.resolveChannelId(soundEnabled = false, soundUriString = "default")
        )
        assertEquals(
            HabitNotificationHelper.CHANNEL_SILENT_ID,
            HabitNotificationHelper.resolveChannelId(soundEnabled = true, soundUriString = "silent")
        )

        val defaultId = HabitNotificationHelper.resolveChannelId(soundEnabled = true, soundUriString = "default")
        val alarmId = HabitNotificationHelper.resolveChannelId(soundEnabled = true, soundUriString = "alarm")
        val customId = HabitNotificationHelper.resolveChannelId(
            soundEnabled = true,
            soundUriString = "content://media/internal/audio/media/42"
        )

        assertTrue(defaultId.startsWith(HabitNotificationHelper.CHANNEL_PREFIX))
        assertNotEquals(defaultId, alarmId)
        assertNotEquals(alarmId, customId)
    }

    @Test
    fun durationTimer_computesEndMillisAndEntityFlagCorrectly() {
        val startMillis = 1_700_000_000_000L
        assertNull(HabitReminderScheduler.computeTimerEndMillis(0, startMillis))

        val endAt30m = HabitReminderScheduler.computeTimerEndMillis(30, startMillis)
        assertEquals(startMillis + 30 * 60_000L, endAt30m)

        val timedHabit = HabitEntity(
            time = "15:55",
            title = "Main HP",
            type = HabitType.NEGATIVE,
            durationMinutes = 30,
            timerEndAtMillis = endAt30m
        )
        assertTrue(timedHabit.isDurationTimer)

        val dailyHabit = HabitEntity(
            time = "06:00",
            title = "Minum air",
            type = HabitType.POSITIVE,
            durationMinutes = 0
        )
        assertFalse(dailyHabit.isDurationTimer)
    }
}
