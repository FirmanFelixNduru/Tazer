package com.tazer.taskorganizer.domain

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPlannerTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val monday = LocalDate.of(2026, 11, 30)
    private fun at(day: LocalDate, minute: Int) = day.atStartOfDay(zone).toInstant().toEpochMilli() + minute * 60_000L
    private fun routine(
        id: String, minutes: Int = 60, part: DayPart = DayPart.EVENING, fixed: Int? = null, priority: Int = 2,
        days: Int = RoutineSpec.EVERY_DAY, active: Boolean = true,
    ) = RoutineSpec(id, id.replaceFirstChar(Char::uppercase), "Pribadi", minutes, days, part, fixed, priority, active)

    private val kuliah = ScheduleRule("kuliah", "Kuliah", 1, 8 * 60 + 25, 15 * 60 + 40)

    @Test
    fun fourLayersKeepFixedAndEventsAndSlotRoutinesAroundThemWithTheBuffer() {
        val event = EventSpec("rapat", "Rapat", monday.toEpochDay(), monday.toEpochDay(), 16 * 60, 17 * 60)
        val layers = DailyPlanner.dayLayers(monday, listOf(kuliah), listOf(event), listOf(routine("gym")), 10)
        assertEquals(MinuteBlock(505, 940), layers.fixed.single().second)
        assertEquals(MinuteBlock(960, 1020), layers.events.single().second)
        // Sore starts at 15:00 but the fixed block ends 15:40 (+10) and the event starts 16:00 (−10): too short.
        assertEquals(MinuteBlock(1030, 1090), layers.routines.placed.single().block)
    }

    @Test
    fun bufferChangeRecalculatesFlexibleStarts() {
        val gym = listOf(routine("gym"))
        val hard = listOf(MinuteBlock(505, 940))
        val starts = DailyPlanner.BUFFER_PRESETS.map { buffer ->
            DailyPlanner.placeRoutines(1, hard, gym, buffer).placed.single().block.start
        }
        assertEquals(DailyPlanner.BUFFER_PRESETS.map { 940 + it }, starts)
        // A custom value is honoured and out-of-range input is clamped to the 0–180 contract.
        assertEquals(940 + 25, DailyPlanner.placeRoutines(1, hard, gym, 25).placed.single().block.start)
        assertEquals(940 + 180, DailyPlanner.placeRoutines(1, hard, gym, 999).placed.single().block.start)
    }

    @Test
    fun pinnedStartWinsOverAutoSlotAndClearingItReturnsToThePart() {
        val pinned = routine("baca", minutes = 30, part = DayPart.MORNING, fixed = 16 * 60 + 30)
        val placed = DailyPlanner.placeRoutines(1, emptyList(), listOf(pinned), 10).placed.single()
        assertEquals(MinuteBlock(990, 1020), placed.block)
        assertTrue(placed.pinned)
        val auto = DailyPlanner.placeRoutines(1, emptyList(), listOf(pinned.copy(fixedStartMinute = null)), 10).placed.single()
        assertEquals(MinuteBlock(DayPart.MORNING.startMinute, DayPart.MORNING.startMinute + 30), auto.block)
    }

    @Test
    fun pinnedConflictWithFixedMovesAfterItAndIsFlagged() {
        val placed = DailyPlanner.placeRoutines(1, listOf(MinuteBlock(505, 940)), listOf(routine("ibadah", 15, fixed = 12 * 60)), 5)
            .placed.single()
        assertEquals(945, placed.block.start)
        assertTrue(placed.displaced)
    }

    @Test
    fun priorityDecidesWhoKeepsTheContestedSlotAndOrderIsDeterministic() {
        val low = routine("a-low", 120, DayPart.AFTERNOON, priority = 1)
        val high = routine("z-high", 120, DayPart.AFTERNOON, priority = 3)
        val first = DailyPlanner.placeRoutines(1, emptyList(), listOf(low, high), 0)
        val second = DailyPlanner.placeRoutines(1, emptyList(), listOf(high, low), 0)
        assertEquals(first, second)
        assertEquals(660, first.placed.first { it.routine.id == "z-high" }.block.start)
        assertEquals(780, first.placed.first { it.routine.id == "a-low" }.block.start)
    }

    @Test
    fun inactiveOffDayAndOverflowingRoutinesAreHandled() {
        val tuesdayOnly = routine("selasa", days = 1 shl 1)
        val inactive = routine("off", active = false)
        val huge = routine("panjang", minutes = 720, part = DayPart.NIGHT)
        val day = DailyPlanner.placeRoutines(1, listOf(MinuteBlock(300, 1380)), listOf(tuesdayOnly, inactive, huge), 0)
        assertTrue(day.placed.isEmpty())
        assertEquals(listOf("panjang"), day.unplaced.map { it.id })
    }

    @Test
    fun urgentBlockShiftsFlexibleRoutinesButNeverTheFixedLayer() {
        val adjustments = DayAdjustments(urgent = MinuteBlock(15 * 60 + 50, 17 * 60 + 30), earliestMinute = 15 * 60 + 50)
        val layers = DailyPlanner.dayLayers(monday, listOf(kuliah), emptyList(), listOf(routine("gym")), 10, adjustments)
        assertEquals(MinuteBlock(505, 940), layers.fixed.single().second)
        assertEquals(17 * 60 + 40, layers.routines.placed.single().block.start)
    }

    @Test
    fun lightModeDefersNonCriticalRoutinesAndLateDeadlineTasks() {
        val critical = routine("obat", 10, priority = 3)
        val optional = routine("gym", priority = 2)
        val day = DailyPlanner.placeRoutines(1, emptyList(), listOf(critical, optional), 10, DayAdjustments(light = true))
        assertEquals(listOf("obat"), day.placed.map { it.routine.id })
        assertEquals(listOf("gym"), day.deferred.map { it.id })

        val urgentTask = SchedulingTask("soon", at(monday, 1300), 0, 60, 3)
        val laterTask = SchedulingTask("later", at(monday.plusDays(5), 600), 0, 60, 3)
        val notBefore = DailyPlanner.taskNotBefore(listOf(urgentTask, laterTask), monday, zone, DayAdjustments(light = true))
        assertEquals(mapOf("later" to at(monday.plusDays(1), 0)), notBefore)
    }

    @Test
    fun geserMovesOneRoutineToALaterSlotOrToTomorrow() {
        val gym = routine("gym")
        val base = DailyPlanner.placeRoutines(1, emptyList(), listOf(gym), 10).placed.single()
        val later = DailyPlanner.placeRoutines(1, emptyList(), listOf(gym), 10,
            DayAdjustments(routineNotBefore = mapOf("gym" to base.block.end + 10))).placed.single()
        assertEquals(base.block.end + 10, later.block.start)

        val skipped = DailyPlanner.placeRoutines(1, emptyList(), listOf(gym.copy(daysMask = 1)), 10, DayAdjustments(skippedRoutines = setOf("gym")))
        assertTrue(skipped.placed.isEmpty())
        val tomorrow = DailyPlanner.placeRoutines(2, emptyList(), listOf(gym.copy(daysMask = 1)), 10, DayAdjustments(extraRoutines = setOf("gym")))
        assertEquals("gym", tomorrow.placed.single().routine.id)
    }

    @Test
    fun susunUlangReslotsMissedRoutinesAfterNowButKeepsDoneOnes() {
        val morning = routine("baca", 30, DayPart.MORNING)
        val done = routine("jalan", 30, DayPart.MORNING)
        val day = DailyPlanner.placeRoutines(1, emptyList(), listOf(morning, done), 0,
            DayAdjustments(earliestMinute = 10 * 60, doneRoutines = setOf("jalan")))
        assertEquals(300, day.placed.first { it.routine.id == "jalan" }.block.start)
        assertEquals(600, day.placed.first { it.routine.id == "baca" }.block.start)
    }

    @Test
    fun eventBlocksCoverTimedSingleAndMultiDayEventsOnly() {
        val day = monday.toEpochDay()
        assertNull(DailyPlanner.eventBlock(EventSpec("a", "Libur", day, day, null, null), monday))
        assertEquals(MinuteBlock(600, 660), DailyPlanner.eventBlock(EventSpec("b", "Temu", day, day, 600, null), monday))
        val trip = EventSpec("c", "Trip", day, day + 2, 1200, 600)
        assertEquals(MinuteBlock(1200, 1440), DailyPlanner.eventBlock(trip, monday))
        assertEquals(MinuteBlock(0, 1440), DailyPlanner.eventBlock(trip, monday.plusDays(1)))
        assertEquals(MinuteBlock(0, 600), DailyPlanner.eventBlock(trip, monday.plusDays(2)))
    }

    @Test
    fun taskLayerFillsGapsAroundRoutinesWithTheBufferAndHonoursGeser() {
        val now = at(monday, 15 * 60)
        val task = SchedulingTask("essay", at(monday.plusDays(1), 1200), 0, 50, 3)
        val gym = Scheduler.localBlock(monday, zone, 16 * 60, 17 * 60)!!
        val plan = DailyPlanner.planTasks(listOf(task), listOf(kuliah), zone, 8 * 60, 22 * 60, now,
            layerBlocks = listOf(gym), bufferMinutes = 10)
        val first = plan.sessions.first()
        // 15:00–15:40 is kuliah (+10 buffer), 16:00 gym (−10): the gap is too short, so work starts at 17:10.
        assertEquals(at(monday, 17 * 60 + 10), first.startAt)

        val shifted = DailyPlanner.planTasks(listOf(task), emptyList(), zone, 8 * 60, 22 * 60, now,
            notBefore = mapOf("essay" to at(monday, 20 * 60)))
        assertTrue(shifted.sessions.all { it.startAt >= at(monday, 20 * 60) })
    }

    @Test
    fun withoutLayersTheTaskLayerIsExactlyTheWeightedScheduler() {
        val now = at(monday, 9 * 60)
        val tasks = listOf(SchedulingTask("a", at(monday.plusDays(2), 600), 0, 120, 4), SchedulingTask("b", at(monday.plusDays(3), 600), 1, 90, 2))
        assertEquals(
            Scheduler.plan(tasks, listOf(kuliah), zone, 8 * 60, 22 * 60, now),
            DailyPlanner.planTasks(tasks, listOf(kuliah), zone, 8 * 60, 22 * 60, now),
        )
    }

    @Test
    fun openSubtasksBreakTiesBetweenOtherwiseEqualTasks() {
        val now = at(monday, 9 * 60)
        val deadline = at(monday.plusDays(1), 600)
        val ranked = Scheduler.rank(listOf(
            SchedulingTask("few", deadline, 0, 60, 3, openSubtasks = 1),
            SchedulingTask("many", deadline, 0, 60, 3, openSubtasks = 4),
        ), now)
        assertEquals(listOf("many", "few"), ranked.map { it.id })
    }

    @Test
    fun plannerRunsWellUnderFiftyMilliseconds() {
        val routines = (1..30).map { routine("r$it", 30 + it % 4 * 15, DayPart.entries[it % 4], priority = it % 3 + 1) }
        val events = (0..20).map { EventSpec("e$it", "E", monday.toEpochDay() + it % 7, monday.toEpochDay() + it % 7, 600 + it * 10, 660 + it * 10) }
        repeat(5) { DailyPlanner.reservedBlocks(at(monday, 480), zone, listOf(kuliah), events, routines, 10, emptyMap()) }
        val started = System.nanoTime()
        DailyPlanner.reservedBlocks(at(monday, 480), zone, listOf(kuliah), events, routines, 10, emptyMap())
        assertTrue((System.nanoTime() - started) / 1_000_000 < 50)
    }
}
