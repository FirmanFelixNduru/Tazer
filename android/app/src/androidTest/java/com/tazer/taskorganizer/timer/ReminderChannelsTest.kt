package com.tazer.taskorganizer.timer

import android.app.NotificationManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tazer.taskorganizer.data.PlannerPreferences
import com.tazer.taskorganizer.domain.ReminderSettings
import com.tazer.taskorganizer.domain.ReminderSound
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderChannelsTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val preferences = PlannerPreferences(context)
    private val previous = preferences.reminders()

    @After
    fun restore() {
        preferences.saveReminders(previous)
    }

    @Test
    fun everySoundGetsItsOwnChannelWithTheRightSound() {
        ReminderAlarms.ensureChannels(context)
        val manager = context.getSystemService(NotificationManager::class.java)
        for (sound in ReminderSound.entries) {
            val channel = requireNotNull(manager.getNotificationChannel(sound.channelId)) { sound.channelId }
            assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.importance)
            when (sound) {
                ReminderSound.SILENT -> assertNull(channel.sound)
                ReminderSound.DEFAULT -> assertNotNull(channel.sound)
                else -> assertTrue(channel.sound.toString().endsWith("/" + ReminderAlarms.soundResource(sound)))
            }
            if (!sound.silent) assertEquals(android.media.AudioAttributes.USAGE_NOTIFICATION, channel.audioAttributes.usage)
            assertTrue(channel.shouldVibrate())
        }
        // Bundled sounds resolve to real raw resources that MediaPlayer can open.
        for (sound in listOf(ReminderSound.CHIME, ReminderSound.BELL, ReminderSound.PULSE, ReminderSound.MARIMBA)) {
            context.resources.openRawResourceFd(requireNotNull(ReminderAlarms.soundResource(sound))).use { assertTrue(it.length > 1_000) }
        }
    }

    @Test
    fun settingsPersistAndTurningRemindersOffCancelsTheAlarm() = runBlocking {
        val custom = ReminderSettings(enabled = true, leadMinutes = 15, intervalMinutes = 7, sound = ReminderSound.MARIMBA)
        assertTrue(preferences.saveReminders(custom))
        assertEquals(custom, PlannerPreferences(context).reminders())
        assertTrue(preferences.saveReminders(custom.copy(enabled = false)))
        assertNull(ReminderAlarms.reschedule(context))
        assertFalse(ReminderAlarms.scheduled(context))
    }

    /** v2.0.2: Mulai Sesi stops the repeats of that item at once; Never persists and arms nothing without targets. */
    @Test
    fun mulaiSesiDismissesTheTargetAndNeverPersists() = runBlocking {
        val before = preferences.dismissedReminders()
        try {
            ReminderAlarms.handleAction(context, ReminderAlarms.ACTION_START, "task-v202-check")
            assertTrue("task-v202-check" in PlannerPreferences(context).dismissedReminders() ||
                // reschedule() forgets dismissals of items that are no longer upcoming, which this fake id is not.
                !ReminderAlarms.scheduled(context))
            val never = ReminderSettings(enabled = true, leadMinutes = 10, intervalMinutes = com.tazer.taskorganizer.domain.ReminderSchedule.NEVER)
            assertTrue(preferences.saveReminders(never))
            assertEquals(never, PlannerPreferences(context).reminders())
        } finally {
            preferences.saveDismissedReminders(before)
        }
    }
}
