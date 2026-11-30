package com.tazer.taskorganizer.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** v2.0.1: Waktu luang vs Jeda, Naikkan jadwal / Kembalikan, dropdown + Kustom values, and the Kalender modes. */
class RefinementTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val monday = LocalDate.of(2026, 11, 30)
    private val kuliah = ScheduleRule("kuliah", "Kuliah & Praktikum", 1, 8 * 60 + 25, 15 * 60 + 40)
    private fun routine(id: String, part: DayPart = DayPart.EVENING, fixed: Int? = null, minutes: Int = 60) =
        RoutineSpec(id, id, "Olahraga", minutes, RoutineSpec.EVERY_DAY, part, fixed, RoutineSpec.PRIORITY_MEDIUM, true)

    @Test
    fun shortGapsAreJedaAndLongGapsAreWaktuLuangWithoutTheBufferText() {
        assertEquals(GapKind.BUFFER, TimelineGaps.kind(10, 10))
        assertEquals(GapKind.BUFFER, TimelineGaps.kind(0, 10))
        // Alignment noise just above the buffer never reads as free time.
        assertEquals(GapKind.BUFFER, TimelineGaps.kind(19, 10))
        assertEquals(GapKind.FREE, TimelineGaps.kind(20, 10))
        assertEquals(GapKind.OVERLAP, TimelineGaps.kind(-5, 10))
        // 15:40 → 17:45 with a 10 minute jeda: "Waktu luang 1 j 55 m".
        val gap = 17 * 60 + 45 - (15 * 60 + 40)
        assertEquals(GapKind.FREE, TimelineGaps.kind(gap, 10))
        assertEquals("1 j 55 m", TimelineGaps.format(TimelineGaps.freeMinutes(gap, 10)))
        assertEquals("45 m", TimelineGaps.format(45))
        // Two focus sessions use the preset break as their jeda.
        assertEquals(GapKind.BUFFER, TimelineGaps.kind(10, maxOf(0, FocusPreset.DEFAULT.breakMinutes)))
    }

    @Test
    fun raiseMovesTheFlexibleChainToPreviousEndPlusBufferAndKeepsItsSpacing() {
        val chain = listOf(FlexibleBlock("gym", true, 17 * 60 + 45), FlexibleBlock("makalah", false, 18 * 60 + 55),
            FlexibleBlock("baca", true, 20 * 60))
        val plan = requireNotNull(TimelineGaps.raise(15 * 60 + 40, 10, chain))
        assertEquals(15 * 60 + 50, plan.newStart)
        assertEquals(mapOf("gym" to 15 * 60 + 50, "baca" to 18 * 60 + 5), plan.routines)
        assertEquals(mapOf("makalah" to 17 * 60), plan.tasks)
        // Never before now on today, and nothing to do when the block would barely move.
        assertEquals(16 * 60 + 30, TimelineGaps.raise(15 * 60 + 40, 10, chain, earliestMinute = 16 * 60 + 30)?.newStart)
        assertNull(TimelineGaps.raise(15 * 60 + 40, 10, chain, earliestMinute = 17 * 60 + 40))
        assertNull(TimelineGaps.raise(15 * 60 + 40, 10, emptyList()))
    }

    @Test
    fun raisedRoutineMovesUpWhileFixedAndEventsStayAndKembalikanRestores() {
        // Gym prefers Malam, so the planner leaves 15:40–18:30 free after Kuliah.
        val gym = routine("gym", DayPart.NIGHT)
        val event = EventSpec("rapat", "Rapat", monday.toEpochDay(), monday.toEpochDay(), 20 * 60, 21 * 60)
        val before = DailyPlanner.dayLayers(monday, listOf(kuliah), listOf(event), listOf(gym), 10)
        val original = before.routines.placed.single()
        assertEquals(18 * 60 + 30, original.block.start)
        assertFalse(original.raised)

        val plan = requireNotNull(TimelineGaps.raise(before.fixed.single().second.end, 10,
            listOf(FlexibleBlock("gym", true, original.block.start))))
        val raisedDay = TimelineGaps.apply(DayAdjustments(), plan, 0L)
        val after = DailyPlanner.dayLayers(monday, listOf(kuliah), listOf(event), listOf(gym), 10, raisedDay)
        val raised = after.routines.placed.single()
        assertEquals(MinuteBlock(15 * 60 + 50, 16 * 60 + 50), raised.block)
        assertTrue(raised.raised)
        assertEquals(before.fixed, after.fixed)
        assertEquals(before.events, after.events)

        val restored = TimelineGaps.restore(raisedDay, setOf("gym"), emptySet())
        assertEquals(DayAdjustments(), restored)
        assertEquals(original, DailyPlanner.dayLayers(monday, listOf(kuliah), listOf(event), listOf(gym), 10, restored).routines.placed.single())
    }

    @Test
    fun raisedRoutineNeverOverlapsAHardBlockOrALockedRoutine() {
        val event = EventSpec("uts", "UTS", monday.toEpochDay(), monday.toEpochDay(), 16 * 60, 17 * 60)
        val gym = routine("gym", DayPart.NIGHT, minutes = 60)
        val day = DayAdjustments(raisedRoutines = mapOf("gym" to 15 * 60 + 50))
        val block = DailyPlanner.dayLayers(monday, listOf(kuliah), listOf(event), listOf(gym), 10, day).routines.placed.single().block
        // 15:50 + 60 would hit the 16:00 event, so the first fit after it wins: 17:10.
        assertEquals(MinuteBlock(17 * 60 + 10, 18 * 60 + 10), block)
        // A locked (pinned) routine ignores a raise.
        val pinned = routine("ngaji", fixed = 19 * 60)
        val placed = DailyPlanner.placeRoutines(1, emptyList(), listOf(pinned), 10, DayAdjustments(raisedRoutines = mapOf("ngaji" to 600)))
        assertEquals(19 * 60, placed.placed.single().block.start)
        assertFalse(placed.placed.single().raised)
    }

    @Test
    fun raisingATaskHeldByGeserLowersItsNotBeforeAndKembalikanBringsItBack() {
        val dayStart = monday.atStartOfDay(zone).toInstant().toEpochMilli()
        val held = dayStart + (19 * 60) * 60_000L
        val day = DayAdjustments(taskNotBefore = mapOf("makalah" to held, "other" to dayStart))
        val plan = RaisePlan(16 * 60, emptyMap(), mapOf("makalah" to 16 * 60, "free" to 16 * 60, "other" to 16 * 60))
        val raised = TimelineGaps.apply(day, plan, dayStart)
        assertEquals(dayStart + 16 * 60 * 60_000L, raised.taskNotBefore["makalah"])
        assertEquals(mapOf("makalah" to held), raised.raisedTasks)
        // Tasks without a Geser target, or already earlier, are left to the scheduler.
        assertEquals(dayStart, raised.taskNotBefore["other"])
        assertFalse("free" in raised.taskNotBefore)
        assertEquals(day, TimelineGaps.restore(raised, emptySet(), setOf("makalah")))
        // Susun Ulang Otomatis starts from a fresh adjustment, so every raise is gone.
        assertTrue(DayAdjustments(earliestMinute = 600).raisedRoutines.isEmpty())
    }

    @Test
    fun dropdownChoicesKeepOldValuesAndAcceptCustomOnesInRange() {
        assertEquals(3, FormChoices.presetIndex(60, FormChoices.DURATION_PRESETS))
        assertEquals(-1, FormChoices.presetIndex(75, FormChoices.DURATION_PRESETS))
        assertEquals(75, FormChoices.parseMinutes(" 75 ", RoutineSpec.DURATION_RANGE))
        assertNull(FormChoices.parseMinutes("4", RoutineSpec.DURATION_RANGE))
        assertNull(FormChoices.parseMinutes("181", 1..180))
        assertEquals(25, FormChoices.parseMinutes("25", 1..180))
        // An older category that is no longer suggested still shows (once) in the dropdown.
        assertEquals(listOf("Kuliah", "Olahraga", "Statistika Lama"),
            FormChoices.categoryOptions(listOf("Kuliah", "Olahraga", "kuliah"), "Statistika Lama"))
        assertEquals(listOf("Kuliah", "Olahraga"), FormChoices.categoryOptions(listOf("Kuliah", "Olahraga"), ""))
        // + Kustom → Pakai adds a new name once; blanks, duplicates and over-long names are not saved.
        assertEquals(listOf("Kuliah", "Musik"), FormChoices.withCustomCategory(listOf("Kuliah"), "  Musik "))
        assertNull(FormChoices.withCustomCategory(listOf("Musik"), "musik"))
        assertNull(FormChoices.withCustomCategory(emptyList(), "   "))
        assertNull(FormChoices.withCustomCategory(emptyList(), "x".repeat(61)))
    }

    @Test
    fun repeatDropdownMapsMasksAndShowsDayChipsOnlyForCustomOrThrice() {
        assertEquals(RepeatChoice.EVERY_DAY, RepeatChoice.of(RoutineSpec.EVERY_DAY))
        assertEquals(RepeatChoice.WEEKDAYS, RepeatChoice.of(0b001_1111))
        assertEquals(RepeatChoice.WEEKEND, RepeatChoice.of(0b110_0000))
        assertEquals(RepeatChoice.THRICE, RepeatChoice.of(0b001_0101))
        assertEquals(RepeatChoice.CUSTOM, RepeatChoice.of(0b000_0011))
        assertEquals(listOf(false, false, false, true, true), RepeatChoice.entries.map { it.showsDays })
        val spec = RoutineSpec("g", "Gym", "", 60, requireNotNull(RepeatChoice.THRICE.mask), DayPart.EVENING, null, 2, true)
        assertEquals(listOf(1, 3, 5), (1..7).filter(spec::runsOn))
        val toggled = FormChoices.toggleDay(0b001_0101, 1)
        assertEquals(0b001_0111, toggled)
        assertEquals(RepeatChoice.CUSTOM, FormChoices.choiceAfterToggle(toggled))
        assertEquals(RepeatChoice.THRICE, FormChoices.choiceAfterToggle(FormChoices.toggleDay(toggled, 1)))
    }

    @Test
    fun monthGridIsSundayFirstWithWholeWeeksAndAtMostThreeDots() {
        val december = CalendarMonth.cells(YearMonth.of(2026, 12))
        assertEquals(0, december.size % 7)
        // 1 Desember 2026 is a Tuesday: Min and Sen are blank.
        assertEquals(listOf(null, null), december.take(2))
        assertEquals(LocalDate.of(2026, 12, 1), december[2])
        assertEquals(31, december.count { it != null })
        assertEquals(LocalDate.of(2026, 11, 1), CalendarMonth.cells(YearMonth.of(2026, 11)).first())
        assertEquals(listOf(AgendaKind.FIXED, AgendaKind.EVENT, AgendaKind.ROUTINE),
            CalendarMonth.dots(listOf(AgendaKind.TASK, AgendaKind.ROUTINE, AgendaKind.EVENT, AgendaKind.FIXED, AgendaKind.EVENT)))
        assertEquals(listOf(AgendaKind.TASK), CalendarMonth.dots(listOf(AgendaKind.TASK, AgendaKind.TASK)))
    }

    @Test
    fun agendaModeListsTheActiveMonthChronologically() {
        val d1 = LocalDate.of(2026, 12, 1)
        val d2 = LocalDate.of(2026, 12, 2)
        val entries = listOf(
            AgendaEntry("fixed", d2, AgendaKind.FIXED, "Statistik", 13 * 60, 15 * 60 + 40),
            AgendaEntry("uts", d2, AgendaKind.EVENT, "UTS RPL", 9 * 60, 11 * 60),
            AgendaEntry("hack", d2, AgendaKind.EVENT, "Hackathon", null, null, "Multi-hari"),
            AgendaEntry("gym", d1, AgendaKind.ROUTINE, "Gym Sore", 17 * 60 + 45, 18 * 60 + 45),
            AgendaEntry("next", LocalDate.of(2027, 1, 3), AgendaKind.TASK, "Laporan", 23 * 60 + 59, null),
        )
        val list = CalendarMonth.monthAgenda(YearMonth.of(2026, 12), entries)
        assertEquals(listOf("gym", "hack", "uts", "fixed"), list.map { it.key })
        assertEquals("09:00 – 11:00", CalendarMonth.timeLabel(list[2]))
        assertEquals("Seharian", CalendarMonth.timeLabel(list[1]))
        assertEquals("23:59", CalendarMonth.timeLabel(entries.last()))
        assertEquals(listOf("Bulan", "Agenda"), CalendarView.entries.map { it.label })
    }
}
