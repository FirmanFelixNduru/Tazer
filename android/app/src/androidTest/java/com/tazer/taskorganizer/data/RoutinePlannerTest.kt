package com.tazer.taskorganizer.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tazer.taskorganizer.domain.DayAdjustments
import com.tazer.taskorganizer.domain.DayPart
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Room v6 routines, the local planner preferences, and the task layer planning around them. */
@RunWith(AndroidJUnit4::class)
class RoutinePlannerTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val zone = ZoneId.of("Asia/Jakarta")
    private lateinit var database: TazerDatabase
    private lateinit var preferences: PlannerPreferences
    private val uid = "planner-" + UUID.randomUUID()

    @Before
    fun setUp() = runBlocking {
        database = Room.inMemoryDatabaseBuilder(context, TazerDatabase::class.java).build()
        preferences = PlannerPreferences(context)
        TaskRepository(database).saveProfile(uid, zone.id, 480, 1320)
    }

    @After
    fun tearDown() {
        preferences.saveBuffer(uid, 10)
        database.close()
    }

    @Test
    fun routinesSaveEditToggleDeleteAndRenameCategoryTransactionally() = runBlocking {
        val routines = RoutineRepository(database)
        val id = routines.save(uid, null, RoutineDraft("Gym", "Olahraga", 60, 0b11111, DayPart.EVENING, null, 2), 1)
        routines.save(uid, id, RoutineDraft("Gym", "Olahraga", 45, 0b11111, DayPart.EVENING, 16 * 60 + 30, 3), 2)
        val edited = routines.observe(uid).first().single()
        assertEquals(Triple(45, 16 * 60 + 30, 1L), Triple(edited.durationMinutes, edited.fixedStartMinute, edited.createdAt))
        assertTrue(routines.setActive(uid, id, false))
        assertEquals(false, routines.observe(uid).first().single().active)
        TaskRepository(database).createTask(uid, "Lari", "Olahraga", "", System.currentTimeMillis() + 86_400_000, 2, 30, 0)
        routines.renameCategory(uid, "Olahraga", "Kebugaran")
        assertEquals("Kebugaran", routines.observe(uid).first().single().category)
        assertEquals("Kebugaran", TaskRepository(database).observeTasks(uid).first().single().course)
        assertTrue(routines.delete(uid, id))
        assertTrue(routines.observe(uid).first().isEmpty())
        // Routines are device-local in 2.0.0: no Cloud Sync journal rows are written for them.
        database.query("SELECT COUNT(*) FROM SyncEntry WHERE kind NOT IN ('profile','tasks','subtasks','fixed_schedules','calendar_events','work_sessions')", null).use {
            it.moveToFirst()
            assertEquals(0, it.getInt(0))
        }
    }

    @Test
    fun taskLayerPlansAroundRoutinesWithTheTransitionBufferAndGeser() = runBlocking {
        val day = LocalDate.now(zone).plusDays(1)
        val now = day.atTime(15, 0).atZone(zone).toInstant().toEpochMilli()
        val routines = RoutineRepository(database)
        routines.save(uid, null, RoutineDraft("Gym", "Olahraga", 60, 0b1111111, DayPart.EVENING, 16 * 60, 3), 1)
        preferences.saveBuffer(uid, 15)
        val source = PlannerLayerSource(database, preferences)
        val repository = TaskRepository(database, layers = source::layers)
        val task = repository.createTask(uid, "Esai", "Kuliah", "", now + 3 * 86_400_000L, 3, 50, 0)
        val sessions = repository.rebuildPlan(uid, now).sessions
        assertTrue(sessions.isNotEmpty())
        // Gym 16:00–17:00 plus a 15-minute transition on both sides stays free of focus work.
        val guardStart = day.atTime(15, 45).atZone(zone).toInstant().toEpochMilli()
        val guardEnd = day.atTime(17, 15).atZone(zone).toInstant().toEpochMilli()
        assertTrue(sessions.all { it.endAt <= guardStart || it.startAt >= guardEnd })

        preferences.saveDay(uid, day.toEpochDay(), DayAdjustments(taskNotBefore = mapOf(task.id to day.atTime(20, 0).atZone(zone).toInstant().toEpochMilli())))
        val shifted = repository.rebuildPlan(uid, now).sessions
        assertTrue(shifted.all { it.startAt >= day.atTime(20, 0).atZone(zone).toInstant().toEpochMilli() })
        preferences.saveDay(uid, day.toEpochDay(), DayAdjustments())
        Unit
    }

    @Test
    fun migratesRoomV5ToV6WithoutTouchingExistingRows() = runBlocking {
        val name = "routine-migrate-$uid.db"
        try {
            context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
                db.setForeignKeyConstraintsEnabled(true)
                instrumentation.context.assets.open("tazer-v3.sql").bufferedReader().useLines { lines -> lines.forEach { db.execSQL(it) } }
                db.execSQL("INSERT INTO UserProfile VALUES (?, 'Asia/Jakarta',480,1320,NULL)", arrayOf(uid))
                db.execSQL("INSERT INTO Task VALUES (?,?,'Existing','Kuliah','',900000,2,25,25,'OFFLINE','PENDING',0,NULL)",
                    arrayOf("t-$uid", uid))
                db.version = 3
            }
            val migrated = TazerDatabase.open(context, name)
            try {
                assertEquals(6, migrated.openHelper.writableDatabase.version)
                assertEquals("Existing", migrated.tazerDao().findTask(uid, "t-$uid")?.title)
                assertTrue(RoutineRepository(migrated).observe(uid).first().isEmpty())
                RoutineRepository(migrated).save(uid, null, RoutineDraft("Baca", "Pribadi", 30, 1, DayPart.NIGHT, null, 1), 3)
                assertEquals("Baca", RoutineRepository(migrated).observe(uid).first().single().title)
            } finally {
                migrated.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    /** v2.0.1: + Kustom categories, custom reminder minutes and a Naikkan jadwal survive a fresh preferences instance. */
    @Test
    fun customDropdownValuesAndRaisedScheduleSurviveRestart() {
        val original = preferences.reminders()
        try {
            val categories = requireNotNull(com.tazer.taskorganizer.domain.FormChoices.withCustomCategory(preferences.categories(uid), "Musik"))
            assertTrue(preferences.saveCategories(uid, categories))
            assertTrue(preferences.saveReminders(original.copy(enabled = true, leadMinutes = 25, intervalMinutes = 7)))
            val today = LocalDate.now(zone).toEpochDay()
            val raised = DayAdjustments(raisedRoutines = mapOf("gym" to 950), raisedTasks = mapOf("makalah" to 1_796_000_000_000))
            assertTrue(preferences.saveDay(uid, today, raised))

            val reopened = PlannerPreferences(context)
            assertTrue("Musik" in reopened.categories(uid))
            assertEquals(null, com.tazer.taskorganizer.domain.FormChoices.withCustomCategory(reopened.categories(uid), "musik"))
            assertEquals(25, reopened.reminders().leadMinutes)
            assertEquals(7, reopened.reminders().intervalMinutes)
            assertEquals(raised, reopened.day(uid, today))
            assertEquals(raised, reopened.snapshot(uid, today).day(today))
            // Susun Ulang Otomatis writes a fresh adjustment, so the raise is gone.
            assertTrue(reopened.saveDay(uid, today, DayAdjustments(earliestMinute = 600)))
            assertTrue(PlannerPreferences(context).day(uid, today).raisedRoutines.isEmpty())
        } finally {
            preferences.saveCategories(uid, emptyList())
            preferences.saveDay(uid, LocalDate.now(zone).toEpochDay(), DayAdjustments())
            preferences.saveReminders(original)
        }
    }

    /** v2.0.2: Never (0) and a started routine survive a restart; a v2.0.1 interval stays as it was. */
    @Test
    fun neverIntervalStartedRoutineAndUnheldRaiseSurviveRestart() {
        val original = preferences.reminders()
        val today = LocalDate.now(zone).toEpochDay()
        try {
            assertTrue(preferences.saveReminders(original.copy(enabled = true, intervalMinutes = 15)))
            assertEquals(15, PlannerPreferences(context).reminders().intervalMinutes)
            assertTrue(preferences.saveReminders(original.copy(enabled = true, intervalMinutes = com.tazer.taskorganizer.domain.ReminderSchedule.NEVER)))
            val reopened = PlannerPreferences(context).reminders()
            assertEquals(com.tazer.taskorganizer.domain.ReminderSchedule.NEVER, reopened.intervalMinutes)
            assertTrue(reopened.never)
            val day = DayAdjustments(startedRoutines = setOf("gym"),
                raisedTasks = mapOf("makalah" to com.tazer.taskorganizer.domain.TimelineGaps.NO_PREVIOUS_HOLD))
            assertTrue(preferences.saveDay(uid, today, day))
            assertEquals(day, PlannerPreferences(context).day(uid, today))
        } finally {
            preferences.saveDay(uid, today, DayAdjustments())
            preferences.saveReminders(original)
        }
    }
}
