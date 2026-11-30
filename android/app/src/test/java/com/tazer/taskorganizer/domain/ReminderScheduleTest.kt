package com.tazer.taskorganizer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderScheduleTest {
    private val minute = 60_000L
    private val start = 1_000_000 * minute
    private val gym = ReminderTarget("routine-gym", "Gym", "Rutinitas", start)

    @Test
    fun presetIntervalsRepeatUntilTheStart() {
        for (interval in ReminderSchedule.INTERVAL_PRESETS) {
            val times = ReminderSchedule.fireTimes(start, 30, interval)
            assertEquals(start - 30 * minute, times.first())
            assertTrue(times.all { it < start })
            assertTrue(times.zipWithNext().all { (a, b) -> b - a == interval * minute })
        }
        assertEquals(listOf(-10L, -5L).map { start + it * minute }, ReminderSchedule.fireTimes(start, 10, 5))
        assertEquals(listOf(start - 15 * minute), ReminderSchedule.fireTimes(start, 15, 15))
        assertEquals(listOf(-15L, -5L).map { start + it * minute }, ReminderSchedule.fireTimes(start, 15, 10))
        assertEquals(listOf(start - 20 * minute), ReminderSchedule.fireTimes(start, 20, 20))
    }

    @Test
    fun customIntervalIsValidatedBetweenOneAndOneHundredEighty() {
        assertEquals(7, ReminderSchedule.parseMinutes(" 7 "))
        assertEquals(1, ReminderSchedule.parseMinutes("1"))
        assertEquals(180, ReminderSchedule.parseMinutes("180"))
        assertNull(ReminderSchedule.parseMinutes("0"))
        assertNull(ReminderSchedule.parseMinutes("181"))
        assertNull(ReminderSchedule.parseMinutes("-3"))
        assertNull(ReminderSchedule.parseMinutes("lima"))
        assertEquals(listOf(-10L, -3L).map { start + it * minute }, ReminderSchedule.fireTimes(start, 10, 7))
    }

    @Test
    fun nextFireSkipsDismissedPastAndDisabledTargets() {
        val on = ReminderSettings(enabled = true, leadMinutes = 10, intervalMinutes = 5)
        assertEquals(start - 10 * minute, ReminderSchedule.nextFire(listOf(gym), on, start - 60 * minute, emptySet()))
        assertEquals(start - 5 * minute, ReminderSchedule.nextFire(listOf(gym), on, start - 10 * minute, emptySet()))
        assertNull(ReminderSchedule.nextFire(listOf(gym), on, start - 5 * minute, emptySet()))
        assertNull(ReminderSchedule.nextFire(listOf(gym), on, start - 60 * minute, setOf(gym.id)))
        assertNull(ReminderSchedule.nextFire(listOf(gym), on.copy(enabled = false), start - 60 * minute, emptySet()))
    }

    @Test
    fun dueDeliversEachTargetOnceEvenAfterALateAlarm() {
        val on = ReminderSettings(enabled = true, leadMinutes = 15, intervalMinutes = 10)
        val essay = ReminderTarget("task-essay", "Essay", "Tugas", start + 2 * minute)
        val due = ReminderSchedule.due(listOf(essay, gym), on, start - 20 * minute, start - 10 * minute, emptySet())
        assertEquals(listOf(gym, essay), due)
        assertTrue(ReminderSchedule.due(listOf(gym), on, start - 10 * minute, start - 10 * minute, emptySet()).isEmpty())
        assertTrue(ReminderSchedule.due(listOf(gym), on, start - 20 * minute, start - 10 * minute, setOf(gym.id)).isEmpty())
    }

    @Test
    fun everySoundHasItsOwnNotificationChannel() {
        val expected = mapOf(
            ReminderSound.DEFAULT to "tazer_reminder_default", ReminderSound.CHIME to "tazer_reminder_chime",
            ReminderSound.BELL to "tazer_reminder_bell", ReminderSound.PULSE to "tazer_reminder_pulse",
            ReminderSound.MARIMBA to "tazer_reminder_marimba", ReminderSound.SILENT to "tazer_reminder_silent",
        )
        assertEquals(expected, ReminderSound.entries.associateWith { it.channelId })
        assertEquals(ReminderSound.entries.size, ReminderSound.entries.map { it.channelId }.toSet().size)
        ReminderSound.entries.forEach { assertEquals(it, ReminderSound.fromChannel(it.channelId)) }
        assertEquals(listOf(ReminderSound.SILENT), ReminderSound.entries.filter { it.silent })
        assertEquals(ReminderSound.DEFAULT, ReminderSound.fromName("unknown"))
    }
}
