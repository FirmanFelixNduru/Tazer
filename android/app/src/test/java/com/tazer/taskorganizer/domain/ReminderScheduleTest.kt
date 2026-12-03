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
    fun presetIntervalsRepeatUntilTheStartAndRingAtTheStart() {
        for (interval in ReminderSchedule.INTERVAL_PRESETS) {
            val times = ReminderSchedule.fireTimes(start, 30, interval)
            assertEquals(start - 30 * minute, times.first())
            assertEquals(start, times.last())
            assertTrue(times.dropLast(1).all { it < start })
            assertTrue(times.dropLast(1).zipWithNext().all { (a, b) -> b - a == interval * minute })
        }
        assertEquals(listOf(-10L, -5L, 0L).map { start + it * minute }, ReminderSchedule.fireTimes(start, 10, 5))
        assertEquals(listOf(start - 15 * minute, start), ReminderSchedule.fireTimes(start, 15, 15))
        assertEquals(listOf(-15L, -5L, 0L).map { start + it * minute }, ReminderSchedule.fireTimes(start, 15, 10))
    }

    @Test
    fun neverRemindsOnceAtTheLeadTimeWithoutRepeats() {
        assertEquals(0, ReminderSchedule.NEVER)
        val never = ReminderSettings(enabled = true, leadMinutes = 10, intervalMinutes = ReminderSchedule.NEVER)
        assertTrue(never.never)
        val late = gym.copy(repeatUntil = start + 120 * minute)
        assertEquals(listOf(start - 10 * minute), ReminderSchedule.fireTimes(start, 10, ReminderSchedule.NEVER, late.repeatUntil))
        assertEquals(start - 10 * minute, ReminderSchedule.nextFire(listOf(late), never, start - 60 * minute, emptySet()))
        assertNull(ReminderSchedule.nextFire(listOf(late), never, start - 10 * minute, emptySet()))
        assertNull(ReminderSchedule.nextFire(listOf(late), never, start + 5 * minute, emptySet()))
        assertEquals(listOf(late), ReminderSchedule.due(listOf(late), never, start - 11 * minute, start - 10 * minute, emptySet()))
        assertTrue(ReminderSchedule.due(listOf(late), never, start - 10 * minute, start + 30 * minute, emptySet()).isEmpty())
        assertEquals("Pengingat 1x (Never) · Chime Lembut", never.copy(sound = ReminderSound.CHIME).summary)
        assertEquals("Ulangi tiap 5 mnt · Chime Lembut", never.copy(intervalMinutes = 5, sound = ReminderSound.CHIME).summary)
        assertEquals("Pengingat mati · Default Sistem", ReminderSettings().summary)
    }

    @Test
    fun repeatsKeepRingingPastTheStartUntilTheSafetyStop() {
        // Gym 14:00–15:00, interval 5: 13:50, 13:55, 14:00, then 14:05, 14:10 … while not started.
        val end = start + 60 * minute
        val dayEnd = start + 10 * 60 * minute
        val until = ReminderSchedule.repeatUntil(start, end, dayEnd)
        assertEquals(end + ReminderSchedule.GRACE_AFTER_END_MINUTES * minute, until)
        // The safety stop never crosses midnight.
        assertEquals(start + 90 * minute, ReminderSchedule.repeatUntil(start, end, start + 90 * minute))
        val times = ReminderSchedule.fireTimes(start, 10, 5, until)
        assertEquals(listOf(-10L, -5L, 0L, 5L, 10L, 15L).map { start + it * minute }, times.take(6))
        assertTrue(times.last() < until)
        assertEquals(until - 5 * minute, times.last())

        val target = gym.copy(repeatUntil = until)
        val on = ReminderSettings(enabled = true, leadMinutes = 10, intervalMinutes = 5)
        assertEquals(start, ReminderSchedule.nextFire(listOf(target), on, start - 5 * minute, emptySet()))
        assertEquals(start + 5 * minute, ReminderSchedule.nextFire(listOf(target), on, start, emptySet()))
        assertEquals(start + 10 * minute, ReminderSchedule.nextFire(listOf(target), on, start + 7 * minute, emptySet()))
        assertEquals(listOf(target), ReminderSchedule.due(listOf(target), on, start + 4 * minute, start + 5 * minute, emptySet()))
        assertNull(ReminderSchedule.nextFire(listOf(target), on, until, emptySet()))
        // Fixed schedules and events cannot be started: they ring at the start and stop.
        assertNull(ReminderSchedule.nextFire(listOf(gym), on, start, emptySet()))
        assertEquals("Sudah lewat 5 mnt dari jam mulai (14:00) · Ketuk Mulai Sesi untuk menghentikan pengingat",
            ReminderSchedule.message(target, start + 5 * minute, "14:00"))
        assertEquals("Waktunya mulai: Rutinitas 14:00", ReminderSchedule.message(target, start, "14:00"))
        assertEquals("Rutinitas mulai 14:00 · 10 menit lagi", ReminderSchedule.message(target, start - 10 * minute, "14:00"))
    }

    @Test
    fun mulaiSesiSelesaiOrTutupStopTheRepeatsAtOnce() {
        // Mulai Sesi, Selesai and Tutup all add the target to the dismissed set; a started routine or a started
        // focus session also leaves the target list, so nothing more is armed.
        val target = gym.copy(repeatUntil = start + 180 * minute)
        val on = ReminderSettings(enabled = true, leadMinutes = 10, intervalMinutes = 5)
        assertEquals(start + 15 * minute, ReminderSchedule.nextFire(listOf(target), on, start + 12 * minute, emptySet()))
        assertNull(ReminderSchedule.nextFire(listOf(target), on, start + 12 * minute, setOf(target.id)))
        assertTrue(ReminderSchedule.due(listOf(target), on, start + 12 * minute, start + 15 * minute, setOf(target.id)).isEmpty())
        assertNull(ReminderSchedule.nextFire(emptyList(), on, start + 12 * minute, emptySet()))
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
        assertEquals(listOf(-10L, -3L, 0L).map { start + it * minute }, ReminderSchedule.fireTimes(start, 10, 7))
    }

    @Test
    fun nextFireSkipsDismissedPastAndDisabledTargets() {
        val on = ReminderSettings(enabled = true, leadMinutes = 10, intervalMinutes = 5)
        assertEquals(start - 10 * minute, ReminderSchedule.nextFire(listOf(gym), on, start - 60 * minute, emptySet()))
        assertEquals(start - 5 * minute, ReminderSchedule.nextFire(listOf(gym), on, start - 10 * minute, emptySet()))
        assertEquals(start, ReminderSchedule.nextFire(listOf(gym), on, start - 5 * minute, emptySet()))
        assertNull(ReminderSchedule.nextFire(listOf(gym), on, start, emptySet()))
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
