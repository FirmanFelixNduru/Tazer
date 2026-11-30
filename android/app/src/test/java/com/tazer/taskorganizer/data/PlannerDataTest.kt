package com.tazer.taskorganizer.data

import com.tazer.taskorganizer.domain.DayAdjustments
import com.tazer.taskorganizer.domain.DayPart
import com.tazer.taskorganizer.domain.MinuteBlock
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerDataTest {
    private val routine = Routine("r1", "alice", "Gym", "Olahraga", 60, 0b0010101, DayPart.EVENING.name, 16 * 60 + 30, 3, true, 5)
    private val data = BackupData(UserProfile("alice", "Asia/Jakarta", 480, 1320, null), emptyList(), emptyList(),
        emptyList(), emptyList(), emptyList(), emptyMap(), listOf(routine))

    @Test
    fun routinesRoundTripThroughTheJsonBackup() {
        val decoded = TazerBackup.decode(TazerBackup.encode(data, 1_796_000_000_000, "2.0.0"))
        assertEquals(listOf(routine.copy(ownerUid = "")), decoded.routines)
    }

    @Test
    fun backupsFrom191WithoutRoutinesStillRestoreAndBadRoutinesAreRejected() {
        val old = JSONObject(TazerBackup.encode(data, 1_796_000_000_000, "1.9.1")).apply { remove("routines") }
        assertTrue(TazerBackup.decode(old.toString()).routines.isEmpty())
        val bad = JSONObject(TazerBackup.encode(data, 1_796_000_000_000, "2.0.0"))
        bad.getJSONArray("routines").getJSONObject(0).put("durationMinutes", 0)
        assertThrows(IllegalArgumentException::class.java) { TazerBackup.decode(bad.toString()) }
    }

    @Test
    fun dayAdjustmentsRoundTripThroughPreferencesJson() {
        val day = DayAdjustments(
            urgent = MinuteBlock(900, 1000), light = true, earliestMinute = 900, skippedRoutines = setOf("a"),
            extraRoutines = setOf("b"), routineNotBefore = mapOf("c" to 1100), taskNotBefore = mapOf("t" to 1_796_000_000_000),
            doneRoutines = setOf("d"), raisedRoutines = mapOf("gym" to 950), raisedTasks = mapOf("t" to 1_796_000_900_000),
        )
        assertEquals(day, PlannerPreferences.decodeDay(JSONObject(PlannerPreferences.encodeDay(day).toString())))
        assertEquals(DayAdjustments(), PlannerPreferences.decodeDay(JSONObject("{}")))
    }

    @Test
    fun quickProfilesSeedCategoriesForEveryone() {
        assertEquals(listOf("Mahasiswa", "Pekerja", "Umum"), UserKind.entries.map { it.label })
        assertTrue(UserKind.STUDENT.categories.contains("Kuliah"))
        assertTrue(UserKind.WORKER.categories.contains("Kerja"))
        assertTrue(UserKind.GENERAL.categories.contains("Pribadi"))
    }
}
